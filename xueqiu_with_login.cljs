(ns xueqiu-with-login
  (:require [my-app.browser :as browser]
            [my-app.financial-calculator :as calc]))
;; 访问雪球网站并登录账号，然后获取指定股票的总股本和净资产数据

(require '["playwright" :as playwright])
;;全部采用promise链式调用风格，分步实现各个环节并单独测试（采用page作为参数，纯函数）
;;然后在login-xueqiu中组合调用，采用then连接各个环节，不用async/await，结构也很清晰

;; 使用简化的组件管理system-state，start-component和stop-component
;; 这样可以更方便地控制浏览器的启动和关闭

(def result-map (atom {}))

(defn detect-stock-type [stock-code]
  "检测股票类型：:us 或 :hk"
  (when (string? stock-code)
    (cond
      ;; 美股：包含字母，如 BRK.B, AAPL, MSFT
      (re-matches #"[A-Z\.]+" stock-code) :us
      ;; 港股：5位数字，如 00700, 01800
      (re-matches #"\d{5}" stock-code) :hk
      ;; 默认当作美股处理
      :else :us)))

(defn goto-page [page url]
  (-> page
      (.goto url)))

(defn wait-for-selector [page selector]
  (-> page
      (.waitForSelector selector)))

(defn click-selector [page selector]
  (-> page
      (.click selector)))

(defn input-username [page username]
  (-> (.fill page "input[name='username']" username)))

(defn input-password [page password]
  (-> (.fill page "input[name='password']" password)))

(defn check-auto-login [page]
  (-> page
      (.check ".newLogin_modal__login__automatic_3Jf input[type=\"checkbox\"]")))

(defn check-term-read-by-xpath [page]
  (-> page
      (.getAttribute "//*[@id=\"modal__login__main\"]/div[2]/label/i" "class")
      (.then (fn [class-name]
               (println "XPath 定位的类名:" class-name)
               (if (.includes class-name "newLogin_nochecked_3WZ")
                 (do
                   (println "点击切换到选中状态")
                   (.click page "//*[@id=\"modal__login__main\"]/div[2]/label/i"))  ; ✅ 直接使用 XPath
                 (do
                   (println "已经处于选中状态")
                   (js/Promise.resolve)))))
      (.then (fn []
               (println "✅ 通过 XPath 点击同意服务条款复选框成功")
               page))
      (.catch (fn [error]
                (println "❌ 点击失败:" (.-message error))))))

(defn click-login-button [page]
  (-> page
      (.click ".newLogin_modal__login__btn_viK")  ; ✅ 使用主要类名
      ))

(def human-like-delay browser/human-like-delay)
(def human-like-scroll browser/human-like-scroll)

(defn login-xueqiu [page username password]
  (-> (goto-page page "https://xueqiu.com/")  ; ✅ 调用辅助函数
      (.then (fn [] (human-like-delay page 2000 4000)))
      (.then (fn []
               (println "跳转雪球成功")
               (wait-for-selector page "a:has-text('账号密码登录')")))
      (.then (fn []
               (println "等待登录选择框成功")
               (click-selector page "a:has-text('账号密码登录')")))
      (.then (fn [] (human-like-delay page 1000 2000)))
      (.then (fn []
               (println "点击账号密码登录选择项成功")
               (wait-for-selector page "input[name='username']")))
      (.then (fn []
               (println "等待用户名输入框成功")
               (input-username page username)))
      (.then (fn [] (human-like-delay page 3000 5000)))
      (.then (fn []
               (println "输入用户名成功")
               ;; 输入密码
               (input-password page password)))
      (.then (fn [] (human-like-delay page 3000 5000)))
      (.then (fn []
               (println "输入密码成功")
               (check-auto-login page)))
      ;; 模拟正常浏览行为
      (.then (fn []
               (human-like-scroll page 100 300)))
      (.then (fn [] (human-like-delay page 1000 2000)))
      (.then (fn []
               (println "下次自动登录选择成功")
               (check-term-read-by-xpath page)))
      (.then (fn [] (human-like-delay page 3000 5000)))
      (.then (fn []
               (println "同意服务条款选择成功")
               (click-login-button page)))
      (.then (fn []
               (println "✅ 登录操作完成")))
      (.catch (fn [error]
                (println "❌ 错误:" (.-message error))))))

;; 搜索相关函数
(defn input-search-term [page search-term]
  (-> (.fill page "input[name='q']" search-term)))

(defn submit-search [page]
  (-> page
      (.press "input[name='q']" "Enter")))

(defn click-search-result-by-xpath [page]
  (-> page
      (.click "//*[@id=\"app\"]/div[2]/div/div[3]/div[1]/div[2]/table/tr[2]/td[1]/a/p[1]/span")))


(defn get-currency-info [page]
  (-> page
      (.waitForSelector ".stock-info-currency")
      (.then (fn []
               (.textContent page ".stock-info-currency")))
      (.then (fn [text]
               (println "✅ 提取币种信息成功:" text)
               text))
      (.catch (fn [error]
                (println "❌ 提取币种信息失败:" (.-message error))
                nil))))


;; 更新后的完整工作流 - 重用现有的wait-for-selector
(defn search-and-click-result [page search-term]
  (-> (goto-page page "https://xueqiu.com/")
      (.then (fn []
               (println "跳转雪球首页成功")
               (wait-for-selector page "input[name='q']")))
      (.then (fn [] (human-like-delay page 2000 4000)))

      (.then (fn []
               (println "等待搜索框成功") 
               (input-search-term page search-term)))
      (.then (fn [] (human-like-delay page 2000 4000)))

      (.then (fn []
               (println "输入搜索词成功")
               (submit-search page)))
      (.then (fn [] (human-like-delay page 3000 5000)))
      ;; 模拟正常浏览行为
      (.then (fn []
               (human-like-scroll page 100 300)))

      (.then (fn []
               (println "提交搜索成功")
               ;; 重用现有的wait-for-selector函数，传入XPath
               (wait-for-selector page "//*[@id=\"app\"]/div[2]/div/div[3]/div[1]/div[2]/table/tr[2]/td[1]/a/p[1]/span")))
      (.then (fn []
               (println "等待搜索结果元素成功")
               (click-search-result-by-xpath page)))
      (.then (fn [] (human-like-delay page 3000 5000)))
      (.then (fn []
               (println "✅ 搜索并点击结果完成")
               search-term))
      (.catch (fn [error]
                (println "❌ 搜索并点击结果失败:" (.-message error))))))

(defn get-total-share-capital [page]
  (-> page
      (.waitForSelector "td:has-text('总股本：') span")
      (.then (fn []
               (.textContent page "td:has-text('总股本：') span")))
      (.then (fn [text]
               (println "✅ 提取总股本成功:" text) 
               text))
      (.catch (fn [error]
                (println "❌ 提取总股本失败:" (.-message error))
                nil))))


;; 提取整行数据 - 分步骤获取每个单元格
(defn get-shareholder-equity-row-data [page & [stock-type]]
  (let [selector (if (= stock-type :hk)
                   "tr:has-text('股东权益')"
                   "tr:has-text('归属于母公司股东权益合计')")]
    (println (str "🔍 使用选择器: " selector " (股票类型: " (or stock-type :us) ")"))
    (-> page
        (.waitForSelector selector)
        (.then (fn []
                 (.locator page (str selector " td"))))
        (.then (fn [cells-locator]
                 (.allInnerTexts cells-locator)))
        (.then (fn [row-texts]
                 (println "✅ 提取整行数据成功:" row-texts) 
                 row-texts))
        (.catch (fn [error]
                  (println "❌ 提取整行数据失败:" (.-message error))
                  nil)))))

(defn click-balance-sheet-and-get-new-tab [page]
  (let [context (.context page)
        new-page-promise (.waitForEvent context "page")] 
    (-> (.click page "a:has-text('资产负债表')")
        (.then (fn [] (human-like-delay page 3000 5000)))
        (.then (fn []
                 (println "点击资产负债表链接成功")
                 new-page-promise))
        (.then (fn [new-page]
                 (println "✅ 新标签页获取成功")
                 new-page))
        (.catch (fn [error]
                  (println "❌ 访问资产负债表失败:" (.-message error))
                  nil)))))
               


(println "xueqiu_with_login.cljs loaded")


(comment
  ;;使用方法：选择下面某行末尾，然后按Alt+Enter执行

  ; 启动和停止组件，单独执行
  (browser/start-component)
  (browser/stop-component)
  ;定义page供测试用，注意要取函数结果，必须把browser/get-page用括号包起来
  (def page (browser/get-page))


  ;直接执行login-xueqiu，就可以登录雪球账号，单独执行
  (login-xueqiu (browser/get-page) "18818001168@139.com" "雪球登录密码")


  ;登录后搜索港股代码并点击搜索结果，跳转到该港股或者美股信息页面
  ;现在会自动检测股票类型并使用相应的选择器
  (search-and-click-result page "01800")  ; 港股，使用"股东权益"选择器
  (search-and-click-result page "BRK.B")  ; 美股，使用"归属于母公司股东权益合计"选择器

  ;提取总股本，单独执行
  (let [page (:page @browser/system-state)]
    (->  (search-and-click-result page "01800")
         (.then (fn [stock-code]
                  (swap! result-map assoc :stock-code stock-code)
                  (get-total-share-capital page)))
         (.then (fn [text]
                  (println "✅ 提取总股本成功:" text)
                  (swap! result-map assoc :total-share-capital text)))
         (.catch (fn [error]
                   (println "❌ 提取总股本失败:" (.-message error))
                   nil))))


  ;测试点击资产负债表链接并获取新标签页 
  (let [page (:page @browser/system-state)]
    (->  (click-balance-sheet-and-get-new-tab page)
         (.then (fn [new-page]
                  (println "✅ 存储new-page成功")
                  (swap! result-map assoc :newpage new-page)))
         (.catch (fn [error]
                   (println "❌ 存储new-page失败:" (.-message error))
                   nil))))


  ;; 使用newpage提取股东权益行数据
  ;提取资产负债表中股东权益整行数据
  ;现在会根据股票类型自动选择合适的选择器：
  ; - 港股: "tr:has-text('股东权益')"
  ; - 美股: "tr:has-text('归属于母公司股东权益合计')"
  (let [newpage (:newpage @result-map)
        stock-type (detect-stock-type (:stock-code @result-map))]
    (-> (get-shareholder-equity-row-data newpage stock-type)
        (.then (fn [row-data]
                 (println "✅ 存储股东权益行数据成功")
                 (swap! result-map assoc :shareholder-equity row-data)
                 (get-currency-info newpage)))
        (.then (fn [currency-info]
                 (println "✅ 存储币种信息成功")
                 (swap! result-map assoc :currency-info currency-info)))
        (.catch (fn [error]
                  (println "❌ 存储股东权益行或者币种数据失败:" (.-message error))
                  nil))))

  ;; 使用财务计算模块计算每股净资产
  @result-map
  (calc/process-stock-financial-data @result-map)
  (:net-asset-per-share (calc/process-stock-financial-data @result-map))

  (defn test []
    [1 2])

  (defn test1 []
    (list 1 2))

  (defn test2 [[a b]]
    (+ a b))

  (test)
  (test2 (test))
  (test2 (test1))

  )
