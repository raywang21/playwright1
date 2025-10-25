(ns my-app.browser
  (:require [my-app.anti-detection :as anti-detection]))

(require '["playwright" :as playwright])

;; 简化的系统状态
(defonce system-state (atom {:context nil    ; 持久化上下文
                             :page nil       ; 当前页面
                             :profile-dir nil ; 当前用户数据目录
                             }))
(defn get-page []
  "获取当前页面"
  (:page @system-state))

(defn launch-stealth-persistent-browser []
  "启动隐身持久化浏览器，完全隔离"
  (let [profile-dir (str "xueqiu-profile-" (js/Date.now) "-" (rand-int 1000))]
    (-> (.launchPersistentContext (.-chromium playwright)
                                  profile-dir
                                  (clj->js {:headless false
                                            :args ["--incognito"
                                                   "--no-first-run"
                                                   "--no-default-browser-check"
                                                   "--disable-blink-features=AutomationControlled"
                                                   "--disable-extensions"
                                                   "--disable-plugins"
                                                   "--disable-dev-shm-usage"
                                                   "--disable-accelerated-2d-canvas"
                                                   "--disable-background-timer-throttling"
                                                   "--disable-backgrounding-occluded-windows"
                                                   "--disable-renderer-backgrounding"
                                                   "--disable-features=TranslateUI"
                                                   "--disable-ipc-flooding-protection"
                                                   "--disable-session-crashed-bubble"
                                                   "--disable-infobars"
                                                   "--disable-restore-session-state"
                                                   "--disable-web-security"
                                                   "--disable-features=VizDisplayCompositor"]
                                            :userAgent (str "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
                                                            " (KHTML, like Gecko) Chrome/"
                                                            (+ 118 (rand-int 5)) ".0.0.0 Safari/537.36")
                                            :viewport #js {:width (+ 1024 (rand-int 50))
                                                           :height (+ 768 (rand-int 30))}
                                            :locale (rand-nth ["zh-CN" "en-US" "zh-Hans-CN"])
                                            :timezoneId (rand-nth ["Asia/Shanghai" "Asia/Hong_Kong" "UTC"])
                                            :extraHTTPHeaders #js {"Accept" "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8"
                                                                   "Accept-Language" "zh-CN,zh;q=0.9,en;q=0.8"
                                                                   "Accept-Encoding" "gzip, deflate, br"
                                                                   "DNT" "1"
                                                                   "Connection" "keep-alive"
                                                                   "Upgrade-Insecure-Requests" "1"
                                                                   "Sec-Fetch-Dest" "document"
                                                                   "Sec-Fetch-Mode" "navigate"
                                                                   "Sec-Fetch-Site" "none"
                                                                   "Sec-Fetch-User" "?1"}
                                            :permissions ["geolocation" "notifications" "camera" "microphone"]
                                            :ignoreHTTPSErrors true
                                            :javaScriptEnabled true
                                            :acceptDownloads true}))
        (.then (fn [context]
                 (println "✅ 隐身持久化浏览器启动成功")
                 (println (str "📁 用户数据目录: " profile-dir))
                 (swap! system-state assoc :context context :profile-dir profile-dir)
                 ;; 获取默认页面
                 (.pages context)))
        (.then (fn [pages]
                 (let [default-page (first pages)]
                   (println "✅ 获取默认页面成功")
                   (swap! system-state assoc :page default-page)
                   default-page)))
        (.then (fn [page]
                 ;; 注入反检测脚本
                 (anti-detection/inject-anti-detection-on-page page)
                 page))
        (.catch (fn [error]
                  (println "❌ 启动失败:" (.-message error))
                  nil)))))

(defn cleanup-profile-dir []
  "清理用户数据目录"
  (when-let [profile-dir (:profile-dir @system-state)]
    (let [fs (js/require "fs")]
      (when (.existsSync fs profile-dir)
        (.rmSync fs profile-dir #js {:recursive true :force true})
        (println (str "🗑️ 已清理数据目录: " profile-dir))))))

(defn close-persistent-browser []
  "关闭持久化浏览器"
  (when-let [context (:context @system-state)]
    (-> context
        (.close)
        (.then (fn []
                 (println "✅ 持久化浏览器已关闭")
                 (cleanup-profile-dir)
                 (swap! system-state assoc :context nil :page nil :profile-dir nil)
                 true))
        (.catch (fn [error]
                  (if (.includes (.-message error) "closed")
                    (do
                      (println "⚠️ 浏览器已经关闭")
                      (swap! system-state assoc :context nil :page nil :profile-dir nil)
                      true)
                    (do
                      (println "❌ 关闭失败:" (.-message error))
                      false)))))
    (when-not (:context @system-state)
      (println "⚠️ 没有活动的持久化浏览器")
      false)))

;; 简化的组件管理
(defn start-component []
  "启动组件（使用方案2）"
  (when (:context @system-state)
    (println "⚠️ 检测到现有浏览器，先关闭...")
    (close-persistent-browser))
  (-> (launch-stealth-persistent-browser)
      (.then (fn [page]
               (when page
                 (println "✅ 隐身组件启动完成")
                 page)))))

(defn stop-component []
  "停止组件"
  (close-persistent-browser)
  (println "✅ 组件已停止"))

(defn force-clear-all []
  "强制关闭所有资源"
  (println "🔧 强制关闭所有浏览器...")
  (close-persistent-browser)
  (swap! system-state dissoc :context :page :profile-dir)
  (println "✅ 所有资源已清理"))

(defn human-like-delay [page min-ms max-ms]
  "人性化延迟"
  (let [delay (+ min-ms (rand-int (- max-ms min-ms)))
        _ (println "⏳ 延迟 " delay " 毫秒...")]
    (.waitForTimeout page delay)))

(defn human-like-scroll [page min-scroll max-scroll]
  "人性化滚动"
  (let [scroll-amount (+ min-scroll (rand-int (- max-scroll min-scroll)))
        _ (println "📜 滚动 " scroll-amount " 像素...")]
    (.evaluate page (str "function() { console.log('JavaScript 执行测试'); window.scrollBy(0, " scroll-amount "); return 'test-success'; }()"))))


(defn visit-xueqiu-safe [stock-code]
  "安全访问雪球股票页面"
  (when-let [page (:page @system-state)]
    (-> page
        ;; 先访问首页建立正常浏览历史
        (.goto "https://xueqiu.com/")
        (.then (fn [] (human-like-delay page 2000 4000)))

        ;; 模拟正常浏览行为
        (.then (fn []
                 (human-like-scroll page 100 300)))
        (.then (fn [] (human-like-delay page 1000 2000)))

        ;; 访问股票页面
        (.then (fn []
                 (.goto page (str "https://xueqiu.com/S/" stock-code))))
        (.then (fn [] (human-like-delay page 3000 5000)))

        (.catch (fn [error]
                  (println "❌ 访问失败:" (.-message error))
                  nil)))))

(println "browser.cljs loaded")

(comment
  ;;使用方法：选择下面某行末尾，然后按Alt+Enter执行

  ; 启动和停止组件
  (start-component)
  (stop-component)
  ;定义page供测试用
  (def page (:page @system-state))

  (visit-xueqiu-safe "00700")
  
  )