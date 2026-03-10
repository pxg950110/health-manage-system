class NetworkException implements Exception {
  final String message;
  NetworkException([this.message = '网络错误']);
}

class ServerException implements Exception {
  final int? code;
  final String message;
  ServerException([this.code, this.message = '服务器错误']);
}
class UnauthorizedException implements Exception {
  final String message;
  UnauthorizedException([this.message = '未授权']);
}
class NotFoundException implements Exception {
  final String message;
  NotFoundException([this.message = '资源不存在']);
}
class ValidationException implements Exception {
  final String message;
  ValidationException(this.message);
}

