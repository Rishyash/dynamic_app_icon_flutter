#
# To learn more about a Podspec see http://guides.cocoapods.org/syntax/podspec.html.
# Run `pod lib lint dynamic_app_icon_flutter_plus.podspec` to validate before publishing.
#
Pod::Spec.new do |s|
  s.name             = 'dynamic_app_icon_flutter_plus'
  s.version          = '1.0.1'
  s.summary          = 'Change a Flutter app launcher icon at runtime on iOS and Android.'
  s.description      = <<-DESC
Dynamic App Icon for Flutter enables Flutter apps to change their launcher icon
at runtime, ideal for branding updates, seasonal themes, and feature-based icon switching.
                       DESC
  s.homepage         = 'https://github.com/Rishyash/dynamic_app_icon_flutter'
  s.license          = { :file => '../LICENSE' }
  s.author           = { 'Rishyash' => 'email@example.com' }
  s.source           = { :path => '.' }
  s.source_files = 'dynamic_app_icon_flutter_plus/Sources/dynamic_app_icon_flutter_plus/**/*.swift'
  s.dependency 'Flutter'
  s.platform = :ios, '13.0'

  # Flutter.framework does not contain a i386 slice.
  s.pod_target_xcconfig = { 'DEFINES_MODULE' => 'YES', 'EXCLUDED_ARCHS[sdk=iphonesimulator*]' => 'i386' }
  s.swift_version = '5.0'

  s.resource_bundles = {'dynamic_app_icon_flutter_plus_privacy' => ['dynamic_app_icon_flutter_plus/Sources/dynamic_app_icon_flutter_plus/Resources/PrivacyInfo.xcprivacy']}
end
