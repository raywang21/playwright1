(ns my-app.anti-detection)

;; ============================================================================
;; 模块化反检测JavaScript字符串 - 便于独立调试和执行
;; ============================================================================

;; 模块1: 基础反检测设置
(def anti-detection-basic-js
  "(function() {
    console.log('🔧 [模块1] 开始基础反检测设置...');
    
    try {
      // 移除 webdriver 标记
      Object.defineProperty(navigator, 'webdriver', {
        get: function() { 
          console.log('🔧 webdriver标记已隐藏');
          return false; 
        },
        configurable: true
      });
      
      // 隐藏 Chrome runtime 对象
      if (typeof chrome !== 'undefined') {
        Object.defineProperty(chrome, 'runtime', {
          get: function() { 
            console.log('🔧 Chrome runtime对象已隐藏');
            return Object.create(null); 
          },
          configurable: true
        });
      }
      
      console.log('✅ [模块1] 基础反检测设置完成');
      return 'anti-detection-basic-success';
    } catch (error) {
      console.error('❌ [模块1] 基础反检测设置失败:', error.message);
      return 'anti-detection-basic-error';
    }
  })();")

;; 模块2: 浏览器信息伪造 (增强版)
(def anti-detection-browser-info-js
  "(function() {
    console.log('🌐 [模块2] 开始伪造浏览器信息...');
    
    try {
      // 保存原始插件对象以备回滚
      var originalPlugins = navigator.plugins;
      console.log('🌐 原始插件对象类型:', typeof originalPlugins);
      console.log('🌐 原始插件数量:', originalPlugins ? originalPlugins.length : 'undefined');
      
      // 创建更完整的插件对象
      function createPluginItem(name, filename, description, mimeTypes) {
        var plugin = {
          0: {
            0: mimeTypes[0] || 'application/x-google-chrome-pdf',
            1: name,
            2: mimeTypes[1] || 'Portable Document Format',
            description: description,
            enabledPlugin: plugin,
            length: 1
          },
          description: description,
          filename: filename,
          length: 1,
          name: name,
          item: function(index) { return this[index] || null; },
          namedItem: function(name) { return this[name] || null; }
        };
        
        // 添加数组方法
        for (var i = 0; i < plugin.length; i++) {
          plugin[i.toString()] = plugin[i];
        }
        
        return plugin;
      }
      
      // 创建插件集合
      var pluginsList = [
        createPluginItem(
          'Chrome PDF Plugin',
          'internal-pdf-viewer',
          'Portable Document Format',
          ['application/pdf', 'application/x-google-chrome-pdf']
        ),
        createPluginItem(
          'Chrome PDF Viewer',
          'mhjfbmdgcfjbbpaeojofohoefgiehjai',
          'Portable Document Format',
          ['application/pdf']
        ),
        createPluginItem(
          'Native Client',
          'internal-nacl-plugin',
          'Native Client Executable',
          ['application/x-nacl', 'application/x-pnacl']
        )
      ];
      
      // 创建插件集合对象
      var pluginsCollection = {
        length: pluginsList.length,
        item: function(index) { 
          console.log('🌐 plugins.item() 调用，索引:', index);
          return pluginsList[index] || null; 
        },
        namedItem: function(name) { 
          console.log('🌐 plugins.namedItem() 调用，名称:', name);
          for (var i = 0; i < pluginsList.length; i++) {
            if (pluginsList[i].name === name) {
              return pluginsList[i];
            }
          }
          return null;
        },
        refresh: function() {
          console.log('🌐 plugins.refresh() 调用');
        }
      };
      
      // 添加数组访问支持
      for (var i = 0; i < pluginsList.length; i++) {
        pluginsCollection[i] = pluginsList[i];
        pluginsCollection[i.toString()] = pluginsList[i];
      }
      
      // 添加常用方法
      pluginsCollection.toString = function() {
        return '[object PluginArray]';
      };
      
      Object.defineProperty(navigator, 'plugins', {
        get: function() { 
          console.log('🌐 浏览器插件信息访问 - 返回伪造的插件集合');
          console.log('🌐 插件数量:', pluginsCollection.length);
          return pluginsCollection; 
        },
        configurable: true
      });
      
      // 伪造浏览器语言信息
      Object.defineProperty(navigator, 'languages', {
        get: function() { 
          console.log('🌐 浏览器语言信息访问 - 返回: zh-CN, zh, en');
          return ['zh-CN', 'zh', 'en']; 
        },
        configurable: true
      });
      
      // 伪造平台信息
      Object.defineProperty(navigator, 'platform', {
        get: function() { 
          console.log('🌐 平台信息访问 - 返回: Win32');
          return 'Win32'; 
        },
        configurable: true
      });
      
      // 伪造CPU核心数
      Object.defineProperty(navigator, 'hardwareConcurrency', {
        get: function() { 
          var cores = 4 + Math.floor(Math.random() * 4);
          console.log('🌐 CPU核心数访问 - 返回:', cores);
          return cores; 
        },
        configurable: true
      });
      
      // 添加额外的浏览器属性以增强兼容性
      Object.defineProperty(navigator, 'userAgent', {
        get: function() { 
          console.log('🌐 userAgent访问 - 返回伪造的User-Agent');
          return 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36'; 
        },
        configurable: true
      });
      
      console.log('✅ [模块2] 浏览器信息伪造完成 - 增强版');
      console.log('🌐 调试信息: 插件对象已增强，包含数组方法和属性检查');
      return 'anti-detection-browser-info-success';
    } catch (error) {
      console.error('❌ [模块2] 浏览器信息伪造失败:', error.message);
      console.error('❌ 错误堆栈:', error.stack);
      return 'anti-detection-browser-info-error';
    }
  })();")

;; 模块3: Canvas指纹干扰
(def anti-detection-canvas-js
  "(function() {
    console.log('🎨 [模块3] 开始Canvas指纹干扰...');
    
    try {
      // Canvas 噪声 - toDataURL
      if (typeof HTMLCanvasElement !== 'undefined') {
        var originalToDataURL = HTMLCanvasElement.prototype.toDataURL;
        HTMLCanvasElement.prototype.toDataURL = function(type) {
          console.log('🎨 Canvas toDataURL噪声应用');
          var result = originalToDataURL.apply(this, arguments);
          if (result.length > 100) {
            var dataPart = result.substring(30);
            var noiseChars = dataPart.split('').map(function(char, i) {
              if (i % 10 === 0) {
                return String.fromCharCode(Math.floor(Math.random() * 3) + 48);
              }
              return char;
            }).join('');
            return result.substring(0, 30) + noiseChars;
          }
          return result;
        };
        console.log('🎨 Canvas toDataURL方法已修改');
      }
      
      // Canvas 噪声 - getImageData
      if (typeof CanvasRenderingContext2D !== 'undefined') {
        var originalGetImageData = CanvasRenderingContext2D.prototype.getImageData;
        CanvasRenderingContext2D.prototype.getImageData = function(sx, sy, sw, sh) {
          console.log('🎨 Canvas getImageData噪声应用:', sx, sy, sw, sh);
          var imageData = originalGetImageData.apply(this, arguments);
          var data = imageData.data;
          for (var i = 0; i < data.length; i++) {
            if (i % 4 === 3) {
              data[i] = Math.floor(data[i] + (Math.random() * 4 - 2));
            }
          }
          return imageData;
        };
        console.log('🎨 Canvas getImageData方法已修改');
      }
      
      console.log('✅ [模块3] Canvas指纹干扰完成');
      return 'anti-detection-canvas-success';
    } catch (error) {
      console.error('❌ [模块3] Canvas指纹干扰失败:', error.message);
      return 'anti-detection-canvas-error';
    }
  })();")

;; 模块4: WebGL指纹干扰
(def anti-detection-webgl-js
  "(function() {
    console.log('🎮 [模块4] 开始WebGL指纹干扰...');
    
    try {
      var noiseSeed = Date.now() % 10000;
      console.log('🎮 WebGL噪声种子:', noiseSeed);
      
      // WebGL 噪声 - getParameter
      if (typeof WebGLRenderingContext !== 'undefined') {
        var originalGetParameter = WebGLRenderingContext.prototype.getParameter;
        WebGLRenderingContext.prototype.getParameter = function(pname) {
          console.log('🎮 WebGL getParameter调用:', pname);
          var result = originalGetParameter.apply(this, arguments);
          
          switch(pname) {
            case 37445: // VENDOR
              if (typeof result === 'string') {
                var vendors = ['Google Inc.', 'Mozilla', 'WebKit', 'Microsoft Corporation'];
                var vendor = vendors[noiseSeed % vendors.length];
                console.log('🎮 WebGL VENDOR已修改:', vendor);
                return vendor;
              }
              break;
              
            case 37446: // RENDERER
              if (typeof result === 'string') {
                var renderer = result + ' (' + Math.floor(Math.random() * 1000) + ')';
                console.log('🎮 WebGL RENDERER已修改:', renderer);
                return renderer;
              }
              break;
              
            case 7938: // VERSION
              if (typeof result === 'string') {
                var versions = ['WebGL 1.0', 'WebGL 1.0 (OpenGL)', 'WebGL 1.0 (OpenGL ES)'];
                var version = versions[(noiseSeed + 1) % versions.length];
                console.log('🎮 WebGL VERSION已修改:', version);
                return version;
              }
              break;
              
            case 36347: // FRAGMENT_SHADER_HIGH_FLOAT
              if (Array.isArray(result) && result.length === 2) {
                var modified = [
                  result[0] + (Math.random() * 0.001 - 0.0005),
                  result[1] + (Math.random() * 0.001 - 0.0005)
                ];
                console.log('🎮 WebGL FRAGMENT_SHADER_HIGH_FLOAT已修改');
                return modified;
              }
              break;
              
            case 36348: // FRAGMENT_SHADER_MEDIUM_FLOAT
              if (Array.isArray(result) && result.length === 2) {
                var modified = [
                  result[0] + (Math.random() * 0.001 - 0.0005),
                  result[1] + (Math.random() * 0.001 - 0.0005)
                ];
                console.log('🎮 WebGL FRAGMENT_SHADER_MEDIUM_FLOAT已修改');
                return modified;
              }
              break;
          }
          
          return result;
        };
        console.log('🎮 WebGL getParameter方法已修改');
      }
      
      // WebGL2 噪声
      if (typeof WebGL2RenderingContext !== 'undefined') {
        var originalGetParameter2 = WebGL2RenderingContext.prototype.getParameter;
        WebGL2RenderingContext.prototype.getParameter = function(pname) {
          console.log('🎮 WebGL2 getParameter调用:', pname);
          var result = originalGetParameter2.apply(this, arguments);
          
          switch(pname) {
            case 37445: // VENDOR
              if (typeof result === 'string') {
                var vendors = ['Google Inc.', 'Mozilla', 'WebKit', 'Microsoft Corporation'];
                var vendor = vendors[(noiseSeed + 2) % vendors.length];
                console.log('🎮 WebGL2 VENDOR已修改:', vendor);
                return vendor;
              }
              break;
              
            case 37446: // RENDERER
              if (typeof result === 'string') {
                var renderer = result + ' (WebGL2 - ' + Math.floor(Math.random() * 1000) + ')';
                console.log('🎮 WebGL2 RENDERER已修改:', renderer);
                return renderer;
              }
              break;
              
            case 35724: // SHADING_LANGUAGE_VERSION
              if (typeof result === 'string') {
                var modified = result.replace(/\\d+\\.\\d+/, function(match) {
                  var version = parseFloat(match);
                  return (version + Math.random() * 0.1 - 0.05).toFixed(2);
                });
                console.log('🎮 WebGL2 SHADING_LANGUAGE_VERSION已修改:', modified);
                return modified;
              }
              break;
          }
          
          return result;
        };
        console.log('🎮 WebGL2 getParameter方法已修改');
      }
      
      console.log('✅ [模块4] WebGL指纹干扰完成');
      return 'anti-detection-webgl-success';
    } catch (error) {
      console.error('❌ [模块4] WebGL指纹干扰失败:', error.message);
      return 'anti-detection-webgl-error';
    }
  })();")

;; 模块5: WebGL像素干扰
(def anti-detection-webgl-pixels-js
  "(function() {
    console.log('🖼️ [模块5] 开始WebGL像素干扰...');
    
    try {
      // WebGL readPixels 噪声
      if (typeof WebGLRenderingContext !== 'undefined') {
        var originalReadPixels = WebGLRenderingContext.prototype.readPixels;
        WebGLRenderingContext.prototype.readPixels = function(x, y, width, height, format, type, pixels) {
          console.log('🖼️ WebGL readPixels调用:', x, y, width, height);
          
          originalReadPixels.apply(this, arguments);
          
          if (pixels && width > 0 && height > 0) {
            var pixelCount = width * height;
            for (var i = 0; i < pixelCount; i++) {
              var offset = i * 4;
              if (pixels[offset] !== undefined) {
                pixels[offset] = Math.max(0, Math.min(255, pixels[offset] + Math.floor(Math.random() * 3 - 1.5)));
              }
              if (pixels[offset + 1] !== undefined) {
                pixels[offset + 1] = Math.max(0, Math.min(255, pixels[offset + 1] + Math.floor(Math.random() * 3 - 1.5)));
              }
              if (pixels[offset + 2] !== undefined) {
                pixels[offset + 2] = Math.max(0, Math.min(255, pixels[offset + 2] + Math.floor(Math.random() * 3 - 1.5)));
              }
            }
            console.log('🖼️ 已为WebGL添加噪声到', pixelCount, '个像素');
          }
        };
        console.log('🖼️ WebGL readPixels方法已修改');
      }
      
      // WebGL2 readPixels 噪声
      if (typeof WebGL2RenderingContext !== 'undefined') {
        var originalReadPixels2 = WebGL2RenderingContext.prototype.readPixels;
        WebGL2RenderingContext.prototype.readPixels = function(x, y, width, height, format, type, pixels) {
          console.log('🖼️ WebGL2 readPixels调用:', x, y, width, height);
          
          originalReadPixels2.apply(this, arguments);
          
          if (pixels && width > 0 && height > 0) {
            var pixelCount = width * height;
            for (var i = 0; i < pixelCount; i++) {
              var offset = i * 4;
              if (pixels[offset] !== undefined) {
                pixels[offset] = Math.max(0, Math.min(255, pixels[offset] + Math.floor(Math.random() * 3 - 1.5)));
              }
              if (pixels[offset + 1] !== undefined) {
                pixels[offset + 1] = Math.max(0, Math.min(255, pixels[offset + 1] + Math.floor(Math.random() * 3 - 1.5)));
              }
              if (pixels[offset + 2] !== undefined) {
                pixels[offset + 2] = Math.max(0, Math.min(255, pixels[offset + 2] + Math.floor(Math.random() * 3 - 1.5)));
              }
            }
            console.log('🖼️ 已为WebGL2添加噪声到', pixelCount, '个像素');
          }
        };
        console.log('🖼️ WebGL2 readPixels方法已修改');
      }
      
      console.log('✅ [模块5] WebGL像素干扰完成');
      return 'anti-detection-webgl-pixels-success';
    } catch (error) {
      console.error('❌ [模块5] WebGL像素干扰失败:', error.message);
      return 'anti-detection-webgl-pixels-error';
    }
  })();")

;; 模块6: 屏幕信息伪造
(def anti-detection-screen-js
  "(function() {
    console.log('🖥️ [模块6] 开始屏幕信息伪造...');
    
    try {
      // 常见屏幕分辨率配置
      var screenConfigs = [
        { width: 1920, height: 1080, availWidth: 1920, availHeight: 1040 },
        { width: 1366, height: 768, availWidth: 1366, availHeight: 728 },
        { width: 1440, height: 900, availWidth: 1440, availHeight: 860 },
        { width: 1536, height: 864, availWidth: 1536, availHeight: 824 },
        { width: 1280, height: 720, availWidth: 1280, availHeight: 680 }
      ];
      
      // 随机选择一个屏幕配置
      var configIndex = Math.floor(Math.random() * screenConfigs.length);
      var screenConfig = screenConfigs[configIndex];
      
      // 添加随机偏移量（±10-20像素）
      var randomOffset = function() {
        return Math.floor(Math.random() * 21) - 10;
      };
      
      var fakeWidth = screenConfig.width + randomOffset();
      var fakeHeight = screenConfig.height + randomOffset();
      var fakeAvailWidth = screenConfig.availWidth + randomOffset();
      var fakeAvailHeight = screenConfig.availHeight + randomOffset();
      
      console.log('🖥️ 选择的屏幕配置:', configIndex, screenConfig);
      console.log('🖥️ 最终屏幕尺寸:', fakeWidth + 'x' + fakeHeight);
      console.log('🖥️ 可用屏幕尺寸:', fakeAvailWidth + 'x' + fakeAvailHeight);
      
      // 伪造屏幕宽度
      Object.defineProperty(screen, 'width', {
        get: function() { 
          console.log('🖥️ screen.width访问 - 返回:', fakeWidth);
          return fakeWidth; 
        },
        configurable: true
      });
      
      // 伪造屏幕高度
      Object.defineProperty(screen, 'height', {
        get: function() { 
          console.log('🖥️ screen.height访问 - 返回:', fakeHeight);
          return fakeHeight; 
        },
        configurable: true
      });
      
      // 伪造可用屏幕宽度
      Object.defineProperty(screen, 'availWidth', {
        get: function() { 
          console.log('🖥️ screen.availWidth访问 - 返回:', fakeAvailWidth);
          return fakeAvailWidth; 
        },
        configurable: true
      });
      
      // 伪造可用屏幕高度
      Object.defineProperty(screen, 'availHeight', {
        get: function() { 
          console.log('🖥️ screen.availHeight访问 - 返回:', fakeAvailHeight);
          return fakeAvailHeight; 
        },
        configurable: true
      });
      
      // 伪造颜色深度（24或32位）
      var fakeColorDepth = Math.random() > 0.5 ? 24 : 32;
      Object.defineProperty(screen, 'colorDepth', {
        get: function() { 
          console.log('🖥️ screen.colorDepth访问 - 返回:', fakeColorDepth);
          return fakeColorDepth; 
        },
        configurable: true
      });
      
      // 伪造像素深度（与颜色深度相同）
      Object.defineProperty(screen, 'pixelDepth', {
        get: function() { 
          console.log('🖥️ screen.pixelDepth访问 - 返回:', fakeColorDepth);
          return fakeColorDepth; 
        },
        configurable: true
      });
      
      // 伪造屏幕方向
      var orientations = ['landscape-primary', 'landscape-secondary', 'portrait-primary', 'portrait-secondary'];
      var fakeOrientation = orientations[Math.floor(Math.random() * orientations.length)];
      
      if (screen.orientation) {
        Object.defineProperty(screen.orientation, 'angle', {
          get: function() { 
            var angle = fakeOrientation.includes('landscape') ? 90 : 0;
            console.log('🖥️ screen.orientation.angle访问 - 返回:', angle);
            return angle; 
          },
          configurable: true
        });
        
        Object.defineProperty(screen.orientation, 'type', {
          get: function() { 
            console.log('🖥️ screen.orientation.type访问 - 返回:', fakeOrientation);
            return fakeOrientation; 
          },
          configurable: true
        });
      }
      
      // 伪造设备像素比
      var fakeDevicePixelRatio = (Math.random() > 0.7) ? 1.25 : 1;
      if (window.devicePixelRatio !== undefined) {
        Object.defineProperty(window, 'devicePixelRatio', {
          get: function() { 
            console.log('🖥️ window.devicePixelRatio访问 - 返回:', fakeDevicePixelRatio);
            return fakeDevicePixelRatio; 
          },
          configurable: true
        });
      }
      
      console.log('✅ [模块6] 屏幕信息伪造完成');
      console.log('🖥️ 屏幕尺寸:', fakeWidth + 'x' + fakeHeight);
      console.log('🖥️ 可用区域:', fakeAvailWidth + 'x' + fakeAvailHeight);
      console.log('🖥️ 颜色深度:', fakeColorDepth + '位');
      console.log('🖥️ 屏幕方向:', fakeOrientation);
      return 'anti-detection-screen-success';
    } catch (error) {
      console.error('❌ [模块6] 屏幕信息伪造失败:', error.message);
      return 'anti-detection-screen-error';
    }
  })();")

;; 模块7: 内存信息伪造
(def anti-detection-memory-js
  "(function() {
    console.log('💾 [模块7] 开始内存信息伪造...');
    
    try {
      // 常见设备内存配置（GB）
      var memoryOptions = [2, 4, 8, 16];
      var fakeDeviceMemory = memoryOptions[Math.floor(Math.random() * memoryOptions.length)];
      
      console.log('💾 选择的设备内存:', fakeDeviceMemory + 'GB');
      
      // 伪造设备内存
      if (navigator.deviceMemory !== undefined) {
        Object.defineProperty(navigator, 'deviceMemory', {
          get: function() { 
            console.log('💾 navigator.deviceMemory访问 - 返回:', fakeDeviceMemory);
            return fakeDeviceMemory; 
          },
          configurable: true
        });
      } else {
        // 如果不支持deviceMemory，添加这个属性
        Object.defineProperty(navigator, 'deviceMemory', {
          get: function() { 
            console.log('💾 navigator.deviceMemory访问（新添加）- 返回:', fakeDeviceMemory);
            return fakeDeviceMemory; 
          },
          configurable: true
        });
      }
      
      // 伪造存储管理器信息
      if (navigator.storage && navigator.storage.estimate) {
        var originalEstimate = navigator.storage.estimate;
        navigator.storage.estimate = function() {
          console.log('💾 navigator.storage.estimate调用');
          return Promise.resolve({
            quota: (fakeDeviceMemory * 1024 * 1024 * 1024 * 0.8), // 80%的内存作为存储配额
            usage: Math.floor((fakeDeviceMemory * 1024 * 1024 * 1024 * 0.3) + Math.random() * (fakeDeviceMemory * 1024 * 1024 * 1024 * 0.2)), // 30-50%使用率
            usageDetails: {
              indexedDB: Math.floor((fakeDeviceMemory * 1024 * 1024 * 1024 * 0.1) + Math.random() * (fakeDeviceMemory * 1024 * 1024 * 1024 * 0.1)),
              cache: Math.floor((fakeDeviceMemory * 1024 * 1024 * 1024 * 0.05) + Math.random() * (fakeDeviceMemory * 1024 * 1024 * 1024 * 0.05))
            }
          });
        };
        console.log('💾 navigator.storage.estimate方法已修改');
      }
      
      // 伪造性能内存信息（Chrome特有）
      if (performance && performance.memory) {
        var fakeMemoryLimit = fakeDeviceMemory * 1024 * 1024 * 1024; // 转换为字节
        var fakeUsedJSHeapSize = Math.floor(fakeMemoryLimit * (0.3 + Math.random() * 0.3)); // 30-60%使用率
        var fakeTotalJSHeapSize = Math.floor(fakeMemoryLimit * (0.5 + Math.random() * 0.3)); // 50-80%分配
        
        Object.defineProperty(performance, 'memory', {
          get: function() { 
            console.log('💾 performance.memory访问 - 返回伪造的内存信息');
            return {
              usedJSHeapSize: fakeUsedJSHeapSize,
              totalJSHeapSize: fakeTotalJSHeapSize,
              jsHeapSizeLimit: fakeMemoryLimit
            }; 
          },
          configurable: true
        });
        console.log('💾 performance.memory对象已修改');
      }
      
      // 伪造硬件并发数（如果之前没有设置）
      if (!navigator.hardwareConcurrency || navigator.hardwareConcurrency < 2) {
        var fakeCores = Math.max(2, Math.floor(fakeDeviceMemory / 2)); // 至少2核，内存越大核数越多
        Object.defineProperty(navigator, 'hardwareConcurrency', {
          get: function() { 
            console.log('💾 navigator.hardwareConcurrency访问（内存模块）- 返回:', fakeCores);
            return fakeCores; 
          },
          configurable: true
        });
        console.log('💾 CPU核心数已根据内存调整:', fakeCores);
      }
      
      // 伪造连接信息（影响内存使用策略）
      if (navigator.connection) {
        var connectionTypes = ['4g', 'wifi', 'ethernet'];
        var fakeConnectionType = connectionTypes[Math.floor(Math.random() * connectionTypes.length)];
        
        Object.defineProperty(navigator.connection, 'effectiveType', {
          get: function() { 
            console.log('💾 navigator.connection.effectiveType访问 - 返回:', fakeConnectionType);
            return fakeConnectionType; 
          },
          configurable: true
        });
        
        Object.defineProperty(navigator.connection, 'downlink', {
          get: function() { 
            var downlink = fakeConnectionType === '4g' ? 10 + Math.random() * 10 : 
                          fakeConnectionType === 'wifi' ? 20 + Math.random() * 30 : 50 + Math.random() * 50;
            console.log('💾 navigator.connection.downlink访问 - 返回:', downlink.toFixed(2) + 'Mbps');
            return downlink; 
          },
          configurable: true
        });
        console.log('💾 网络连接信息已修改');
      }
      
      console.log('✅ [模块7] 内存信息伪造完成');
      console.log('💾 设备内存:', fakeDeviceMemory + 'GB');
      console.log('💾 JS堆大小限制:', (fakeDeviceMemory * 1024) + 'MB');
      console.log('💾 当前JS堆使用:', Math.floor(fakeUsedJSHeapSize / 1024 / 1024) + 'MB');
      return 'anti-detection-memory-success';
    } catch (error) {
      console.error('❌ [模块7] 内存信息伪造失败:', error.message);
      return 'anti-detection-memory-error';
    }
  })();")

;; ============================================================================
;; 模块化注入函数
;; ============================================================================

;; 模块映射
(def anti-detection-modules
  {:basic anti-detection-basic-js
   :browser-info anti-detection-browser-info-js
   :canvas anti-detection-canvas-js
   :webgl anti-detection-webgl-js
   :webgl-pixels anti-detection-webgl-pixels-js
   :screen anti-detection-screen-js
   :memory anti-detection-memory-js})


(defn inject-anti-detection-on-page
  "在页面初始化时注入所有反检测模块"
  [page]
  (let [all-modules-js (str anti-detection-basic-js 
                            anti-detection-browser-info-js
                            anti-detection-canvas-js
                            anti-detection-webgl-js
                            anti-detection-webgl-pixels-js
                            anti-detection-screen-js
                            anti-detection-memory-js)]
    (-> page
        (.addInitScript all-modules-js)
        (.then (fn []
                 (println "✅ 所有反检测模块已注册到页面初始化")
                 page)))))

(println "anti-detection.cljs loaded")

(comment
  ;;时区和地理位置的信息伪造没有加入，
  ;;因为有可能国外时区和城市无法访问国内网站
  ;(fake-timezone)
  ;(fake-geolocation)
  
  
  )
