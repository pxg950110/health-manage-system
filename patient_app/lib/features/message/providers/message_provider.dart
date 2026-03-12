import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:patient_app/core/network/api/api_client.dart';
import 'package:patient_app/core/network/api/message_api.dart';
import '../models/message.dart';

/// 消息API提供�?final messageApiProvider = Provider<MessageApi>((ref) {
  return MessageApi(ApiClient.dio);
});

/// 消息列表状�?class MessageListState {
  final List<Message> messages;
  final bool isLoading;
  final String? error;
  final int page;
  final bool hasMore;

  const MessageListState({
    this.messages = const [],
    this.isLoading = false,
    this.error,
    this.page = 1,
    this.hasMore = true,
  });

  bool get hasValue => messages.isNotEmpty || !isLoading;
  MessageListState get value => this;

  MessageListState copyWith({
    List<Message>? messages,
    bool? isLoading,
    String? error,
    int? page,
    bool? hasMore,
  }) {
    return MessageListState(
      messages: messages ?? this.messages,
      isLoading: isLoading ?? this.isLoading,
      error: error,
      page: page ?? this.page,
      hasMore: hasMore ?? this.hasMore,
    );
  }

  T when<T>({
    required T Function() loading,
    required T Function(MessageListState data) data,
    required T Function(String error) error_,
  }) {
    if (isLoading && messages.isEmpty) {
      return loading();
    } else if (error != null && messages.isEmpty) {
      return error_(error!);
    } else {
      return data(this);
    }
  }
}

/// 消息列表Notifier
class MessageListNotifier extends StateNotifier<MessageListState> {
  final MessageApi _api;

  MessageListNotifier(this._api) : super(const MessageListState());

  /// 加载消息列表
  Future<void> loadMessages({
    MessageType? type,
    bool? isRead,
    int page = 1,
    int pageSize = 20,
  }) async {
    state = state.copyWith(isLoading: true, error: null);

    try {
      final response = await _api.getMessages(
        type?.name,
        isRead,
        page,
        pageSize,
      );

      if (page == 1) {
        state = state.copyWith(
          messages: response.data,
          isLoading: false,
          page: page,
          hasMore: response.data.length >= pageSize,
        );
      } else {
        state = state.copyWith(
          messages: [...state.messages, ...response.data],
          isLoading: false,
          page: page,
          hasMore: response.data.length >= pageSize,
        );
      }
    } catch (e) {
      state = state.copyWith(
        isLoading: false,
        error: e.toString(),
      );
    }
  }

  /// 刷新列表
  Future<void> refresh({MessageType? type}) async {
    await loadMessages(type: type, page: 1);
  }

  /// 加载更多
  Future<void> loadMore({MessageType? type}) async {
    if (!state.hasMore || state.isLoading) return;
    await loadMessages(type: type, page: state.page + 1);
  }

  /// 删除消息
  Future<bool> deleteMessage(String messageId) async {
    try {
      await _api.deleteMessage(messageId);
      state = state.copyWith(
        messages: state.messages.where((m) => m.id != messageId).toList(),
      );
      return true;
    } catch (e) {
      state = state.copyWith(error: e.toString());
      return false;
    }
  }

  /// 标记为已�?  Future<bool> markAsRead(String messageId) async {
    try {
      final response = await _api.markAsRead(messageId);
      state = state.copyWith(
        messages: state.messages
            .map((m) => m.id == messageId ? response.data : m)
            .toList(),
      );
      return true;
    } catch (e) {
      state = state.copyWith(error: e.toString());
      return false;
    }
  }

  /// 全部标记为已�?  Future<bool> markAllAsRead({MessageType? type}) async {
    try {
      await _api.markAllAsRead(type?.name);
      state = state.copyWith(
        messages: state.messages
            .map((m) => m.copyWith(isRead: true))
            .toList(),
      );
      return true;
    } catch (e) {
      state = state.copyWith(error: e.toString());
      return false;
    }
  }
}

/// 全部消息列表Provider
final messageListProvider =
    StateNotifierProvider<MessageListNotifier, MessageListState>((ref) {
  final api = ref.watch(messageApiProvider);
  return MessageListNotifier(api);
});

/// 系统通知列表Provider
final systemMessageProvider =
    StateNotifierProvider<MessageListNotifier, MessageListState>((ref) {
  final api = ref.watch(messageApiProvider);
  final notifier = MessageListNotifier(api);
  // 自动加载系统通知
  Future.microtask(() => notifier.loadMessages(type: MessageType.system));
  return notifier;
});

/// 健康提醒列表Provider
final healthMessageProvider =
    StateNotifierProvider<MessageListNotifier, MessageListState>((ref) {
  final api = ref.watch(messageApiProvider);
  final notifier = MessageListNotifier(api);
  // 自动加载健康提醒
  Future.microtask(() => notifier.loadMessages(type: MessageType.health));
  return notifier;
});

/// 预约提醒列表Provider
final appointmentMessageProvider =
    StateNotifierProvider<MessageListNotifier, MessageListState>((ref) {
  final api = ref.watch(messageApiProvider);
  final notifier = MessageListNotifier(api);
  // 自动加载预约提醒
  Future.microtask(() => notifier.loadMessages(type: MessageType.appointment));
  return notifier;
});

/// 消息详情Provider
final messageDetailProvider =
    FutureProvider.family<Message?, String>((ref, messageId) async {
  final api = ref.watch(messageApiProvider);
  try {
    final response = await api.getMessageById(messageId);
    return response.data;
  } catch (e) {
    return null;
  }
});

/// 消息分类统计Provider
final messageCategoryStatsProvider = FutureProvider<MessageCategoryStats>((ref) async {
  final api = ref.watch(messageApiProvider);
  try {
    return await api.getCategoryStats();
  } catch (e) {
    return const MessageCategoryStats();
  }
});

/// 未读消息数量Provider
final unreadMessageCountProvider = Provider<int>((ref) {
  final statsAsync = ref.watch(messageCategoryStatsProvider);
  return statsAsync.when(
    data: (stats) => stats.total,
    loading: () => 0,
    error: (_, __) => 0,
  );
});
