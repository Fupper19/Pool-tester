"""Run from repository root with Python Playwright and Chromium."""
from playwright.sync_api import sync_playwright
import shutil
with sync_playwright() as pw:
    browser=pw.chromium.launch(executable_path=shutil.which("chromium"))
    p=browser.new_page(viewport={"width":360,"height":800})
    p.set_default_timeout(2800)
    errors=[]
    p.on("pageerror",lambda e: errors.append(str(e)))
    p.route("http://localhost/**",lambda r:r.fulfill(path="app/src/main/assets/index.html",content_type="text/html"))
    p.add_init_script("window.Pool={time:()=>window.at??-1,enabled:()=>true,setTime:n=>{window.at=n;showReminder(true)}}")
    p.goto("http://localhost/")
    def tab(name):
        p.click('[data-page="'+name+'"]')
        assert p.evaluate("document.body.scrollWidth <= innerWidth")
    p.click('#edit')
    p.select_option('#shape','direct')
    p.fill('#directVolume','25,5')
    assert p.inner_text('#volumeDetail')=='25,5 m³'
    assert not p.is_visible('#shapeDimensions')
    p.click('#done')
    assert p.inner_text('#volume')=='25,5 m³'
    p.reload()
    assert p.inner_text('#volume')=='25,5 m³'
    tab('dosing')
    p.fill('#dose','2')
    p.fill('#ref','10')
    assert p.inner_text('#result')=='5,1 g'
    tab('pool')
    p.fill('#directVolume','0')
    assert 'gyldig' in p.inner_text('#volumeDetail')
    p.select_option('#shape','rect')
    for key,value in [('a','4'),('b','3'),('d','1,5')]:p.fill('#'+key,value)
    for shape,expected in [('round','18,85'),('oval','14,137'),('rect','18')]:
        p.select_option('#shape',shape)
        assert p.text_content('#volume')==expected+' m³'
    p.click('#done')
    tab('water')
    for val,zone in [('7,4','ok'),('7,2','warn'),('8','bad')]:
        p.fill('#ph',val)
        assert p.get_attribute('#sph','class')==zone
        p.click('#save')
    p.fill('#ph','15');p.click('#save')
    assert 'Kontrollér' in p.inner_text('#msg')
    tab('dosing')
    p.fill('#dose','2,5');p.fill('#ref','10')
    assert p.inner_text('#result')=='4,5 g'
    p.fill('#ref','0');assert 'Indtast' in p.inner_text('#result')
    tab('pool')
    p.fill('#time','14:35');p.click('#enable')
    assert p.evaluate('window.at')==875
    p.click('#disable');assert p.evaluate('window.at')==-1
    p.fill('#losalt','3');p.fill('#hisalt','5');p.click('#apply')
    p.click('#theme');mode=p.get_attribute('body','class')
    p.reload();assert p.get_attribute('body','class')==mode
    assert p.inner_text('#volume')=='18 m³'
    p.fill('#salt','4');assert p.get_attribute('#ssalt','class')=='ok'
    tab('log')
    assert p.locator('#history article').count()==3
    assert p.is_visible('#chart') and p.get_attribute('#chart','width')!='0'
    p.select_option('#metric','cl');assert not p.is_visible('#chart')
    p.click('#clear');p.click('#no');assert p.locator('#history article').count()==3
    p.click('#clear');p.click('#yes');assert p.locator('#history article').count()==0
    for width in [320,768]:
        p.set_viewport_size({'width':width,'height':820})
        for name in ['pool','dosing','log','water']:tab(name)
    assert not errors,errors
    print('UI checks passed')
    browser.close()
