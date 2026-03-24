"""
截图脚本 - 用于捕获登录页面设计稿
需要安装: pip install playwright
"""

try:
    from playwright.sync_api import sync_playwright
    import os

    def capture_design():
        html_file = "file:///E:/appData/health-manager-system/frontend/web-admin/public/login-design-final.html"
        output_file = "E:/appData/health-manager-system/frontend/web-admin/public/login-design-preview.png"

        print("启动浏览器...")
        with sync_playwright() as p:
            browser = p.chromium.launch(headless=True)
            page = browser.new_page(viewport={'width': 1920, 'height': 1080})
            page.goto(html_file)
            page.screenshot(path=output_file, full_page=False)
            browser.close()

        print(f"截图已保存到: {output_file}")
        return True

except ImportError:
    print("Playwright未安装。使用替代方法...")
    print("请手动打开浏览器访问以下文件查看设计:")
    print("file:///E:/appData/health-manager-system/frontend/web-admin/public/login-design-final.html")
    print("\n或者使用浏览器的截图功能捕获设计稿。")
except Exception as e:
    print(f"截图失败: {e}")
    print("\n请手动在浏览器中打开以下文件查看设计:")
    print("file:///E:/appData/health-manager-system/frontend/web-admin/public/login-design-final.html")

if __name__ == "__main__":
    capture_design()
