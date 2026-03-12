import 'package:dio/dio.dart';
import 'package:retrofit/retrofit.dart';
import '../../../features/message/models/message.dart';

part 'message_api.g.dart';

/// 消息API响应包装
class MessageListResponse {
  final List<Message> data;
  final int total;
  final int page;
  final int pageSize;

  MessageListResponse({
    required this.data,
    required this.total,
    required this.page,
    required this.pageSize,
  });

  factory MessageListResponse.fromJson(Map<String, dynamic> json) {
    return MessageListResponse(
      data: (json['data'] as List<dynamic>)
          .map((e) => Message.fromJson(e as Map<String, dynamic>))
          .toList(),
      total: json['total'] as int? ?? 0,
      page: json['page'] as int? ?? 1,
      pageSize: json['pageSize'] as int? ?? 20,
    );
  }
}

/// 单个消息响应包装
class MessageResponse {
  final Message data;

  MessageResponse({required this.data});

  factory MessageResponse.fromJson(Map<String, dynamic> json) {
    return MessageResponse(
      data: Message.fromJson(json['data'] as Map<String, dynamic>),
    );
  }
}

/// 消息API
@RestApi()
abstract class MessageApi {
  factory MessageApi(Dio dio, {String baseUrl}) = _MessageApi;

  /// 获取消息列表
  @GET('/api/v1/messages')
  Future<MessageListResponse> getMessages(
    @Query('type') String? type,
    @Query('isRead') bool? isRead,
    @Query('page') int? page,
    @Query('pageSize') int? pageSize,
  );

  /// 获取消息详情
  @GET('/api/v1/messages/{id}')
  Future<MessageResponse> getMessageById(@Path('id') String messageId);

  /// 获取分类统计
  @GET('/api/v1/messages/stats')
  Future<MessageCategoryStats> getCategoryStats();

  /// 标记消息为已�?  @PUT('/api/v1/messages/{id}/read')
  Future<MessageResponse> markAsRead(@Path('id') String messageId);

  /// 批量标记为已�?  @PUT('/api/v1/messages/batch-read')
  Future<void> batchMarkAsRead(@Body() List<String> messageIds);

  /// 全部标记为已�?  @PUT('/api/v1/messages/read-all')
  Future<void> markAllAsRead(@Query('type') String? type);

  /// 删除消息
  @DELETE('/api/v1/messages/{id}')
  Future<void> deleteMessage(@Path('id') String messageId);

  /// 批量删除消息
  @DELETE('/api/v1/messages/batch')
  Future<void> batchDeleteMessages(@Body() List<String> messageIds);
}
