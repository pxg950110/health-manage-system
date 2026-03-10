#!/bin/bash

###############################################################################
# 健康管家 - 患者端APP构建脚本
# 
# 功能: 自动化构建Android和iOS应用
# 版本: v1.0.0
# 日期: 2026-09-16
###############################################################################

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 版本信息
VERSION="1.0.0"
BUILD_NUMBER=$(date +%Y%m%d%H%M)

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 显示横幅
show_banner() {
    echo "==================================================================="
    echo "  健康管家 - 患者端APP构建脚本"
    echo "  版本: $VERSION"
    echo "  构建号: $BUILD_NUMBER"
    echo "==================================================================="
    echo ""
}

# 检查Flutter环境
check_flutter() {
    log_info "检查Flutter环境..."
    
    if ! command -v flutter &> /dev/null; then
        log_error "Flutter未安装，请先安装Flutter SDK"
        exit 1
    fi
    
    FLUTTER_VERSION=$(flutter --version | head -n 1)
    log_success "Flutter版本: $FLUTTER_VERSION"
    
    # 检查Flutter环境
    flutter doctor
}

# 清理旧构建
clean_build() {
    log_info "清理旧构建..."
    flutter clean
    log_success "清理完成"
}

# 获取依赖
get_dependencies() {
    log_info "获取依赖..."
    flutter pub get
    
    if [ $? -eq 0 ]; then
        log_success "依赖获取成功"
    else
        log_error "依赖获取失败"
        exit 1
    fi
}

# 生成代码
generate_code() {
    log_info "生成代码 (freezed, json_serializable等)..."
    flutter pub run build_runner build --delete-conflicting-outputs
    
    if [ $? -eq 0 ]; then
        log_success "代码生成成功"
    else
        log_warning "代码生成有警告，继续构建..."
    fi
}

# 运行测试
run_tests() {
    log_info "运行单元测试..."
    flutter test --coverage
    
    if [ $? -eq 0 ]; then
        log_success "测试通过"
    else
        log_warning "部分测试失败，请检查"
    fi
}

# 构建Android APK
build_android() {
    log_info "开始构建Android APK..."
    
    # Debug版本
    # flutter build apk --debug
    
    # Release版本
    flutter build apk --release --target-platform android-arm64
    
    if [ $? -eq 0 ]; then
        log_success "Android APK构建成功"
        log_info "APK路径: build/app/outputs/flutter-apk/app-release.apk"
        
        # 显示APK信息
        APK_SIZE=$(du -h build/app/outputs/flutter-apk/app-release.apk | cut -f1)
        log_info "APK大小: $APK_SIZE"
    else
        log_error "Android APK构建失败"
        exit 1
    fi
}

# 构建Android App Bundle (可选)
build_android_bundle() {
    log_info "开始构建Android App Bundle..."
    flutter build appbundle --release --target-platform android-arm64
    
    if [ $? -eq 0 ]; then
        log_success "Android App Bundle构建成功"
        log_info "AAB路径: build/app/outputs/bundle/release/app-release.aab"
    else
        log_warning "Android App Bundle构建失败"
    fi
}

# 构建iOS (仅macOS)
build_ios() {
    if [[ "$OSTYPE" == "darwin"* ]]; then
        log_info "开始构建iOS..."
        
        # Release版本
        flutter build ios --release
        
        if [ $? -eq 0 ]; then
            log_success "iOS构建成功"
            log_info "请使用Xcode进行打包: open ios/Runner.xcworkspace"
        else
            log_error "iOS构建失败"
            exit 1
        fi
    else
        log_warning "iOS构建需要在macOS上执行，跳过"
    fi
}

# 构建Web版本 (可选)
build_web() {
    log_info "开始构建Web版本..."
    flutter build web --release
    
    if [ $? -eq 0 ]; then
        log_success "Web版本构建成功"
        log_info "Web路径: build/web/"
    else
        log_warning "Web版本构建失败"
    fi
}

# 显示构建摘要
show_summary() {
    echo ""
    echo "==================================================================="
    echo "  构建摘要"
    echo "==================================================================="
    log_info "版本: $VERSION"
    log_info "构建号: $BUILD_NUMBER"
    log_info "构建时间: $(date '+%Y-%m-%d %H:%M:%S')"
    echo ""
    log_success "构建完成！"
    echo ""
    echo "输出文件:"
    echo "  - Android APK: build/app/outputs/flutter-apk/app-release.apk"
    echo "  - Android AAB: build/app/outputs/bundle/release/app-release.aab"
    if [[ "$OSTYPE" == "darwin"* ]]; then
        echo "  - iOS: 请使用Xcode打包"
    fi
    echo "==================================================================="
}

# 主函数
main() {
    show_banner
    
    # 解析参数
    BUILD_ANDROID=true
    BUILD_IOS=false
    BUILD_WEB=false
    RUN_TESTS=false
    
    while [[ $# -gt 0 ]]; do
        case $1 in
            --android)
                BUILD_ANDROID=true
                shift
                ;;
            --ios)
                BUILD_IOS=true
                shift
                ;;
            --web)
                BUILD_WEB=true
                shift
                ;;
            --test)
                RUN_TESTS=true
                shift
                ;;
            --all)
                BUILD_ANDROID=true
                BUILD_IOS=true
                BUILD_WEB=true
                RUN_TESTS=true
                shift
                ;;
            *)
                log_warning "未知参数: $1"
                shift
                ;;
        esac
    done
    
    # 执行构建流程
    check_flutter
    clean_build
    get_dependencies
    generate_code
    
    if [ "$RUN_TESTS" = true ]; then
        run_tests
    fi
    
    if [ "$BUILD_ANDROID" = true ]; then
        build_android
        build_android_bundle
    fi
    
    if [ "$BUILD_IOS" = true ]; then
        build_ios
    fi
    
    if [ "$BUILD_WEB" = true ]; then
        build_web
    fi
    
    show_summary
}

# 执行主函数
main "$@"
