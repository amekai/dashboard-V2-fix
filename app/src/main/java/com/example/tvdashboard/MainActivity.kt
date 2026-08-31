package com.example.tvdashboard

import android.app.Activity
import android.os.Bundle
import android.view.KeyEvent
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

/**
 * CDSKP Dashboard - GeckoView 版（自带 Firefox 内核）
 * 
 * 使用 Mozilla GeckoView 替代系统 WebView，彻底绕过电视老旧内核。
 */
class MainActivity : Activity() {

    private lateinit var geckoView: GeckoView
    private lateinit var geckoSession: GeckoSession
    private lateinit var geckoRuntime: GeckoRuntime

    /* 修改这里：改成你的 Dashboard 远程地址 */
    private val DASHBOARD_URL = "https://ops.amekai.top/store-dashboard.html"

    // TV 遥控器 D-pad 导航注入脚本
    private val TV_NAV_JS = """
    (function(){
        if(window.__tvNavInjected)return;window.__tvNavInjected=true;
        var focusables='.nav-item,.period-card,.fs-btn,.sync-btn,.upload-btn,.setting-switch,.pager .pdot,.weekly-bar,.pw-img,.moment-tile,.img-modal-close,.seasonal-audio-toggle';
        var current=null;
        function getAll(){return Array.prototype.slice.call(document.querySelectorAll(focusables)).filter(function(el){return el.offsetParent!==null;});}
        function focusEl(el){if(!el)return;current=el;el.scrollIntoView({behavior:'smooth',block:'center',inline:'center'});el.style.outline='3px solid #22c55e';el.style.outlineOffset='2px';el.style.transition='outline .15s';}
        function blurEl(el){if(el)el.style.outline='';}
        document.addEventListener('keydown',function(e){
            var all=getAll();if(!all.length)return;
            if(!current||!all.includes(current)){current=all[0];focusEl(current);return;}
            var idx=all.indexOf(current);
            var rect=current.getBoundingClientRect();
            var cx=rect.left+rect.width/2,cy=rect.top+rect.height/2;
            function dist(a,b){var dx=a.x-b.x,dy=a.y-b.y;return dx*dx+dy*dy;}
            var next=null,best=Infinity;
            if(e.key==='ArrowRight'||e.key==='Right'){
                for(var i=0;i<all.length;i++){if(i===idx)continue;var r=all[i].getBoundingClientRect();var x=r.left+r.width/2,y=r.top+r.height/2;if(x>cx){var d=dist({x:x,y:y},{x:cx,y:cy});if(d<best){best=d;next=all[i];}}}
            }else if(e.key==='ArrowLeft'||e.key==='Left'){
                for(var i=0;i<all.length;i++){if(i===idx)continue;var r=all[i].getBoundingClientRect();var x=r.left+r.width/2,y=r.top+r.height/2;if(x<cx){var d=dist({x:x,y:y},{x:cx,y:cy});if(d<best){best=d;next=all[i];}}}
            }else if(e.key==='ArrowDown'||e.key==='Down'){
                for(var i=0;i<all.length;i++){if(i===idx)continue;var r=all[i].getBoundingClientRect();var x=r.left+r.width/2,y=r.top+r.height/2;if(y>cy){var d=dist({x:x,y:y},{x:cx,y:cy});if(d<best){best=d;next=all[i];}}}
            }else if(e.key==='ArrowUp'||e.key==='Up'){
                for(var i=0;i<all.length;i++){if(i===idx)continue;var r=all[i].getBoundingClientRect();var x=r.left+r.width/2,y=r.top+r.height/2;if(y<cy){var d=dist({x:x,y:y},{x:cx,y:cy});if(d<best){best=d;next=all[i];}}}
            }else if(e.key==='Enter'||e.key==='OK'||e.keyCode===13||e.keyCode===23){
                current.click();e.preventDefault();return;
            }
            if(next){blurEl(current);focusEl(next);e.preventDefault();}
        });
        var first=getAll()[0];if(first)focusEl(first);
    })();
    """.trimIndent()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        geckoView = findViewById(R.id.geckoView)

        // 创建 GeckoRuntime（Firefox 引擎运行时）
        geckoRuntime = GeckoRuntime.create(this)

        // 创建 Session
        geckoSession = GeckoSession()
        geckoSession.open(geckoRuntime)
        geckoView.setSession(geckoSession)

        // 页面加载完成后注入 TV 导航脚本
        geckoSession.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {}
            override fun onPageStop(session: GeckoSession, success: Boolean) {
                if (success) {
                    geckoSession.loadUri("javascript:$TV_NAV_JS")
                }
            }
            override fun onProgressChange(session: GeckoSession, progress: Int) {}
            override fun onSecurityChange(
                session: GeckoSession,
                securityInfo: GeckoSession.ProgressDelegate.SecurityInformation
            ) {}
        }

        // 加载 Dashboard
        geckoSession.loadUri(DASHBOARD_URL)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (geckoSession.canGoBack) {
                geckoSession.goBack()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        geckoSession.close()
        super.onDestroy()
    }
}
