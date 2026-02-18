####

Profile.vue:481 获取收藏列表失败: Error: 系统异常，请稍后重试
    at request.ts:46:29
    at async Axios.request (axios.js?v=be592805:2251:14)
    at async loadFavoriteList (Profile.vue:477:17)
    at Axios.request (axios.js?v=be592805:2255:41)
    at async loadFavoriteList (Profile.vue:477:17)

    点击进入个人中心后出现此BUG

----

####

CityAttractions.vue:143 Uncaught (in promise) TypeError: attraction.tags?.split is not a function
    at CityAttractions.vue:143:50
    at renderList (chunk-JMZIKGQ3.js?v=be592805:5336:16)
    at Proxy._sfc_render (CityAttractions.vue:175:17)
    at renderComponentRoot (chunk-JMZIKGQ3.js?v=be592805:6676:17)
    at ReactiveEffect.componentUpdateFn [as fn] (chunk-JMZIKGQ3.js?v=be592805:8308:26)
    at ReactiveEffect.run (chunk-JMZIKGQ3.js?v=be592805:507:19)
    at ReactiveEffect.runIfDirty (chunk-JMZIKGQ3.js?v=be592805:545:12)
    at callWithErrorHandling (chunk-JMZIKGQ3.js?v=be592805:2344:33)
    at flushJobs (chunk-JMZIKGQ3.js?v=be592805:2552:9)

    点击进入城市页面后出现此BUG/在城市页面点击偏好标签时出现此BUG/切换排序方式时出现此BUG

----

####

AttractionDetail.vue:282 Uncaught (in promise) TypeError: Cannot read properties of undefined (reading 'toString')
    at Proxy.formatCount (AttractionDetail.vue:282:16)
    at Proxy._sfc_render (AttractionDetail.vue:60:22)
    at renderComponentRoot (chunk-JMZIKGQ3.js?v=be592805:6676:17)
    at ReactiveEffect.componentUpdateFn [as fn] (chunk-JMZIKGQ3.js?v=be592805:8308:26)
    at ReactiveEffect.run (chunk-JMZIKGQ3.js?v=be592805:507:19)
    at ReactiveEffect.runIfDirty (chunk-JMZIKGQ3.js?v=be592805:545:12)
    at callWithErrorHandling (chunk-JMZIKGQ3.js?v=be592805:2344:33)
    at flushJobs (chunk-JMZIKGQ3.js?v=be592805:2552:9)

    点击进入景点界面后出现此BUG

检查这些BUG出自前端还是后端并且进行修复