Clojure浏览器自动化，好处是通过repl可以控制浏览器，修改某个功能时，不必反复的输入用户名和密码，跳转到指定网页，输入参数等。
本质上是用nbb启动repl，在repl中执行clojure script代码，用javascript互操作接口控制playwright来实现 。

# 环境准备
## playwright
npm install --save-dev playwright
npx playwright install chromium
或者npx playwright install chromium firefox webkit
下载的 Chromium 浏览器会存储在特定的目录中
Windows 系统
%USERPROFILE%\AppData\Local\ms-playwright\

## nbb
npm install --save-dev nbb

--save-dev（或简写为 -D）将包安装为开发依赖（development dependencies），这意味着：
1.保存在 package.json 的 devDependencies 中
- 包会被添加到 package.json 文件的 devDependencies 部分
- 而不是 dependencies 部分

# 运行
## nbb的使用
npx nbb src/playwright_connect/example.cljs

## nbb启动repl，然后在calva中可以选择nbb类型，用1337端口连接到这个repl
npx nbb nrepl-server --port 1337

## 加载所有cljs文件
在calva中点击load/evaluate current file下面的
switch Namespaces in repl windows to current namespace，
似乎有助于cljs文件的加载。

## 执行顺序
 ; 启动和停止组件，单独执行
 (browser/start-component)
 ;直接执行login-xueqiu，就可以登录雪球账号，单独执行
 (login-xueqiu (browser/get-page) "18818001168@139.com" "雪球登录密码")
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
 ; 启动和停止组件，单独执行
  (browser/stop-component)                                   

# namespce使用：
## 首先要指定nbb的类路径，即从哪里寻找cljs文件。
### 1、在package.json中加入
"nbb": {
    "classpath": ["src", "."]
}
"nbb": {
"classpath": ["src", "."]
}
这个意思是从项目根目录和src子目录下寻找cljs文件
注意nbb 的 package.json 配置主要影响 nbb 命令行工具
### 2、对于repl，它有自己的启动逻辑，需要显式指定类路径
npx nbb nrepl-server --port 1337 --classpath src;.
意味着从src和.目录下寻找cljs文件
### 3、为了便于使用，还可以在package.json中加上
"scripts": {
    "start": "nbb test.cljs",
    "repl": "npx nbb nrepl-server --port 1337 --classpath src:."
}
这样将来可以用npm run start来执行test.cljs，用npm run repl来启动repl

## 接着要定义库文件，比如在src/my_app下面定义lib.cljs
注意目录名中的my_app会自动被转译成命名空间中的my-app（下划线变成减号）
;; src/my_app/lib.cljs
(ns my-app.lib)

(defn hello []
  (println "Hello from my_app.test!"))


## 最后是在项目根目下的test.cljs中引用
(ns user
  (:require [my-app.lib :as lib]))

(lib/hello)  ; 应该输出 "Hello from my_app.test!"

## 整个项目的结构应该类似下面
d:\RayWang250717\clojure\playwright\
├── src\
│   └── my_app\
│       ├── browser.cljs
│       ├── anti_detection.cljs
│       ├── lib.cljs
├── test.cljs
├── package.json
└── ...

# clojure scipt中调用javascript
不能用() => {}来创建函数，而是要用类似下面的形式
(.then (fn []
                 (.evaluate page "function() { console.log('JavaScript 执行测试'); window.scrollBy(0, 200); return 'test-success'; }()")))
立即执行函数: 使用 (function() { ... })() 而不是 (() => { ... })()


