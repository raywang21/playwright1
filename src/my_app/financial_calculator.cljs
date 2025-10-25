(ns my-app.financial-calculator
  "股票财务数据计算模块")

;; 股东权益数据提取函数
(defn extract-shareholder-equity-from-js-array
  "从JavaScript数组中提取股东权益数据
  
  参数:
  - shareholder-equity-data: JavaScript数组，如 #js [\"股东权益\" \"\" \"\" \"\" \"\" \"\" \"股东权益\" \"3221.90亿\" ...]
  - stock-type: 股票类型，:hk 表示港股，:us 表示美股
  
  返回:
  - 提取的股东权益字符串，如 \"3221.90亿\"
  - 如果提取失败，返回 nil"
  [shareholder-equity-data stock-type]
  (when (and shareholder-equity-data
             (or (= stock-type :hk) (= stock-type :us)))
    (try
      (let [target-index (if (= stock-type :hk) 7 1)  ; 港股取索引7，美股取索引1
            js-array (if (satisfies? ISeq shareholder-equity-data)
                       shareholder-equity-data
                       (js->clj shareholder-equity-data))]
        (when (and js-array 
                   (>= (count js-array) (inc target-index)))
          (let [target-value (nth js-array target-index)]
            (when (and target-value 
                       (string? target-value)
                       (not (empty? target-value)))
              (println (str "✅ 成功提取股东权益数据 (" stock-type "): " target-value))
              target-value))))
      (catch js/Error e
        (println "❌ 提取股东权益数据失败:" (.-message e))
        nil))))

(defn extract-latest-shareholder-equity
  "从股票数据中提取最新的股东权益数据，自动检测股票类型
  
  参数:
  - stock-data: 包含股票数据的map，必须包含 :stock-code 和 :shareholder-equity 键
  
  返回:
  - 提取的股东权益字符串，如 \"3221.90亿\"
  - 如果提取失败，返回 nil"
  [stock-data]
  (when (and (map? stock-data)
             (:stock-code stock-data)
             (:shareholder-equity stock-data))
    (let [stock-code (:stock-code stock-data)
          shareholder-equity-data (:shareholder-equity stock-data)
          stock-type (cond
                      ;; 美股：包含字母，如 BRK.B, AAPL, MSFT
                      (re-matches #"[A-Z\.]+" stock-code) :us
                      ;; 港股：5位数字，如 00700, 01800
                      (re-matches #"\d{5}" stock-code) :hk
                      ;; 默认当作美股处理
                      :else :us)]
      (println (str "📊 检测股票类型: " stock-code " => " stock-type))
      (extract-shareholder-equity-from-js-array shareholder-equity-data stock-type))))

;; 中文单位转换映射
(def unit-multipliers
  {"亿" 100000000
   "万" 10000
   "千" 1000
   "百" 100
   "十" 10
   "" 1})

(defn convert-chinese-unit-to-number
  "将带中文单位的数字字符串转换为以1为单位的数字
  
  参数:
  - value-str: 带中文单位的字符串，如 '21.57亿'、'6679.89亿'
  
  返回:
  - 转换后的数字，如 2157000000、667989000000
  - 如果输入无效，返回 nil"
  [value-str]
  (when (and value-str (string? value-str) (not (empty? value-str)))
    (try
      ;; 使用正则表达式匹配数字和单位
      (let [pattern #"([\d.]+)([亿万千百十]?)"
            match (re-find pattern value-str)]
        (if match
          (let [number-part (second match)
                unit-part (nth match 2)
                multiplier (get unit-multipliers unit-part 1)
                number-value (js/parseFloat number-part)]
            (when (and (js/isNaN number-value) (not= number-value 0))
              (throw (js/Error. "无效的数字格式")))
            (* number-value multiplier))
          (throw (js/Error. "无法解析的格式"))))
      (catch js/Error e
        (println "❌ 转换数字失败:" (.-message e) "输入:" value-str)
        nil))))

(defn calculate-net-asset-per-share
  "计算每股净资产
  
  参数:
  - stock-data: 包含股票数据的map，格式为 {:stock-code \"BRK.B\", :total-share-capital \"21.57亿\", :shareholder-equity \"6679.89亿\"}
  
  返回:
  - 每股净资产数值
  - 如果计算失败，返回 nil"
  [stock-data]
  (when (and (map? stock-data)
             (:total-share-capital stock-data)
             (:shareholder-equity stock-data))
    (let [total-share-capital-str (:total-share-capital stock-data)
          shareholder-equity-str (:shareholder-equity stock-data)
          total-share-capital (convert-chinese-unit-to-number total-share-capital-str)
          shareholder-equity (convert-chinese-unit-to-number shareholder-equity-str)]
      (when (and total-share-capital shareholder-equity (> total-share-capital 0))
        (let [net-asset-per-share (/ shareholder-equity total-share-capital)
              rounded-result (/ (Math/round (* net-asset-per-share 100)) 100)]
          (println (str "✅ 计算每股净资产成功: " 
                       (:stock-code stock-data) " | "
                       "股东权益: " shareholder-equity " | "
                       "总股本: " total-share-capital " | "
                       "每股净资产: " rounded-result))
          rounded-result)))))

(defn process-stock-financial-data
  "完整处理股票财务数据，计算每股净资产
  
  参数:
  - stock-data: 原始股票数据map
  
  返回:
  - 包含计算结果的完整map，格式为:
    {:stock-code BRK.B, 
     :total-share-capital 21.57亿, 
     :shareholder-equity 6679.89亿,
     :net-asset-per-share 309.68}
  - 如果计算失败，返回原始数据（不包含net-asset-per-share字段）"
  [stock-data]
  (let [;; 首先尝试从JavaScript数组中提取股东权益数据
        extracted-shareholder-equity (extract-latest-shareholder-equity stock-data)
        ;; 如果提取成功，使用提取的数据；否则使用原始数据
        processed-data (if extracted-shareholder-equity
                         (assoc stock-data :shareholder-equity extracted-shareholder-equity)
                         stock-data)
        ;; 计算每股净资产
        net-asset-per-share (calculate-net-asset-per-share processed-data)]
    (if net-asset-per-share
      (assoc processed-data :net-asset-per-share net-asset-per-share)
      (do
        (println "❌ 计算每股净资产失败，返回原始数据")
        processed-data))))

(defn batch-calculate-net-asset-per-share
  "批量计算多只股票的每股净资产
  
  参数:
  - stock-data-list: 股票数据列表
  
  返回:
  - 计算结果列表"
  [stock-data-list]
  (when (and stock-data-list (coll? stock-data-list))
    (println (str "📊 开始批量计算 " (count stock-data-list) " 只股票的每股净资产"))
    (mapv process-stock-financial-data stock-data-list)))

(defn format-number-with-unit
  "将数字格式化为带中文单位的字符串（用于显示）
  
  参数:
  - number: 要格式化的数字
  - precision: 保留小数位数，默认为2
  
  返回:
  - 格式化后的字符串，如 '309.68'"
  [number & [precision]]
  (when (and number (number? number) (not (js/isNaN number)))
    (let [prec (or precision 2)
          formatted-number (.toFixed number prec)]
      formatted-number)))

;; 测试用例
(defn test-financial-calculator []
  "测试财务计算函数"
  (println "🧪 开始测试财务计算函数...")
  
  ;; 测试1: 基本功能测试
  (let [test-data {:stock-code "BRK.B" 
                   :total-share-capital "21.57亿" 
                   :shareholder-equity "6679.89亿"}
        result (process-stock-financial-data test-data)]
    (println "测试1 - 基本功能:")
    (println "输入:" test-data)
    (println "输出:" result)
    (println ""))
  
  ;; 测试2: 单位转换测试
  (println "测试2 - 单位转换:")
  (doseq [test-value ["21.57亿" "6679.89亿" "1000万" "500千" "100"]]
    (let [converted (convert-chinese-unit-to-number test-value)]
      (println test-value "=>" converted)))
  (println "")
  
  ;; 测试3: 批量计算测试
  (let [batch-data [{:stock-code "BRK.B" :total-share-capital "21.57亿" :shareholder-equity "6679.89亿"}
                    {:stock-code "AAPL" :total-share-capital "15.5亿" :shareholder-equity "620.5亿"}
                    {:stock-code "MSFT" :total-share-capital "7.5亿" :shareholder-equity "1680.25亿"}]
        batch-result (batch-calculate-net-asset-per-share batch-data)]
    (println "测试3 - 批量计算:")
    (println "输入:" batch-data)
    (println "输出:" batch-result)
    (println ""))
  
  ;; 测试4: JavaScript数组数据提取测试 - 港股
  (println "测试4 - 港股JavaScript数组数据提取:")
  (let [hk-stock-data {:stock-code "01800"
                       :total-share-capital "162.79亿"
                       :shareholder-equity #js ["股东权益" "" "" "" "" "" "股东权益" "3221.90亿" "3134.25亿" "3090.65亿" "3017.67亿" "2900.34亿" "少数股东权益" "1644.34亿" "1543.90亿" "1606.34亿" "1574.33亿" "1480.99亿"]}
        extracted-equity (extract-latest-shareholder-equity hk-stock-data)
        processed-result (process-stock-financial-data hk-stock-data)]
    (println "港股数据:")
    (println "  股票代码:" (:stock-code hk-stock-data))
    (println "  提取的股东权益:" extracted-equity)
    (println "  处理结果:" processed-result)
    (println ""))
  
  ;; 测试5: JavaScript数组数据提取测试 - 美股
  (println "测试5 - 美股JavaScript数组数据提取:")
  (let [us-stock-data {:stock-code "BRK.B"
                       :total-share-capital "21.57亿"
                       :shareholder-equity #js ["归属于母公司股东权益合计" "6679.89亿" "6544.71亿" "6493.68亿" "6290.69亿" "6016.97亿"]}
        extracted-equity (extract-latest-shareholder-equity us-stock-data)
        processed-result (process-stock-financial-data us-stock-data)]
    (println "美股数据:")
    (println "  股票代码:" (:stock-code us-stock-data))
    (println "  提取的股东权益:" extracted-equity)
    (println "  处理结果:" processed-result)
    (println ""))
  
  ;; 测试6: 错误处理测试
  (println "测试6 - 错误处理:")
  (let [invalid-data {:stock-code "INVALID" :total-share-capital "invalid" :shareholder-equity "also-invalid"}
        invalid-result (process-stock-financial-data invalid-data)]
    (println "无效输入:" invalid-data)
    (println "处理结果:" invalid-result))
  
  (println "🧪 测试完成"))

;; 专门测试股东权益提取函数
(defn test-shareholder-equity-extraction []
  "专门测试股东权益提取功能"
  (println "🧪 开始测试股东权益提取功能...")
  
  ;; 测试港股数据提取
  (println "测试港股数据提取:")
  (let [hk-data {:stock-code "01800"
                 :shareholder-equity #js ["股东权益" "" "" "" "" "" "股东权益" "3221.90亿" "3134.25亿" "3090.65亿"]}]
    (println "输入数据:" hk-data)
    (println "提取结果:" (extract-latest-shareholder-equity hk-data))
    (println ""))
  
  ;; 测试美股数据提取
  (println "测试美股数据提取:")
  (let [us-data {:stock-code "BRK.B"
                 :shareholder-equity #js ["归属于母公司股东权益合计" "6679.89亿" "6544.71亿" "6493.68亿"]}]
    (println "输入数据:" us-data)
    (println "提取结果:" (extract-latest-shareholder-equity us-data))
    (println ""))
  
  ;; 测试边界情况
  (println "测试边界情况:")
  (let [edge-cases [
    ;; 空数组
    {:stock-code "00700" :shareholder-equity #js []}
    ;; 索引超出范围
    {:stock-code "00700" :shareholder-equity #js ["股东权益" ""]}
    ;; 缺少股票代码
    {:shareholder-equity #js ["股东权益" "" "" "" "" "" "股东权益" "3221.90亿"]}
    ;; 缺少股东权益数据
    {:stock-code "00700"}]]
    (doseq [case-data edge-cases]
      (println "测试用例:" case-data)
      (println "提取结果:" (extract-latest-shareholder-equity case-data))
      (println "")))
  
  (println "🧪 股东权益提取测试完成"))

(println "financial_calculator.cljs loaded")

;; 使用示例注释
(comment
  ;; 使用方法：选择下面某行末尾，然后按Alt+Enter执行
  
  ;; 测试所有功能
  (test-financial-calculator)
  
  ;; 专门测试股东权益提取功能
  (test-shareholder-equity-extraction)
  
  ;; 单独测试单位转换
  (convert-chinese-unit-to-number "21.57亿")
  (convert-chinese-unit-to-number "6679.89亿")
  (convert-chinese-unit-to-number "1000万")
  
  ;; 计算每股净资产
  (calculate-net-asset-per-share {:stock-code "BRK.B" 
                                  :total-share-capital "21.57亿" 
                                  :shareholder-equity "6679.89亿"})
  
  ;; 完整处理数据
  (process-stock-financial-data {:stock-code "BRK.B" 
                                 :total-share-capital "21.57亿" 
                                 :shareholder-equity "6679.89亿"})
  
  ;; ===== 新功能：从JavaScript数组中提取股东权益数据 =====
  
  ;; 港股数据提取示例
  (extract-latest-shareholder-equity 
    {:stock-code "01800"
     :shareholder-equity #js ["股东权益" "" "" "" "" "" "股东权益" "3221.90亿" "3134.25亿" "3090.65亿" "3017.67亿" "2900.34亿" "少数股东权益" "1644.34亿" "1543.90亿" "1606.34亿" "1574.33亿" "1480.99亿"]})
  
  ;; 美股数据提取示例
  (extract-latest-shareholder-equity 
    {:stock-code "BRK.B"
     :shareholder-equity #js ["归属于母公司股东权益合计" "6679.89亿" "6544.71亿" "6493.68亿" "6290.69亿" "6016.97亿"]})
  
  ;; 处理完整的港股数据（自动提取+计算）
  (process-stock-financial-data 
    {:stock-code "01800"
     :total-share-capital "162.79亿"
     :shareholder-equity #js ["股东权益" "" "" "" "" "" "股东权益" "3221.90亿" "3134.25亿" "3090.65亿" "3017.67亿" "2900.34亿" "少数股东权益" "1644.34亿" "1543.90亿" "1606.34亿" "1574.33亿" "1480.99亿"]})
  
  ;; 处理完整的美股数据（自动提取+计算）
  (process-stock-financial-data 
    {:stock-code "BRK.B"
     :total-share-capital "21.57亿"
     :shareholder-equity #js ["归属于母公司股东权益合计" "6679.89亿" "6544.71亿" "6493.68亿" "6290.69亿" "6016.97亿"]})
  
  ;; 批量计算（支持混合格式）
  (batch-calculate-net-asset-per-share [
    {:stock-code "01800" :total-share-capital "162.79亿" :shareholder-equity #js ["股东权益" "" "" "" "" "" "股东权益" "3221.90亿" "3134.25亿" "3090.65亿"]}
    {:stock-code "BRK.B" :total-share-capital "21.57亿" :shareholder-equity #js ["归属于母公司股东权益合计" "6679.89亿" "6544.71亿" "6493.68亿"]}
    {:stock-code "AAPL" :total-share-capital "15.5亿" :shareholder-equity "620.5亿"}  ; 传统格式仍然支持
    ])
  
  ;; 格式化数字显示
  (format-number-with-unit 309.68333333333334)
  (format-number-with-unit 309.68333333333334 4)
  
  )
