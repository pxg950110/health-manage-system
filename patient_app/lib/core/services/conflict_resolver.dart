import 'sync_service.dart';

/// 冲突解决策略
enum ConflictStrategy {
  localWins,    // 本地优先
  serverWins,   // 服务器优�?  merge,        // 合并（以时间戳较新的为准�?  manual,       // 手动解决
}

/// 冲突解决结果
class ConflictResolution {
  final SyncItem resolvedItem;
  final ConflictStrategy strategy;
  final List<String> mergedFields;
  final List<String> conflicts;
  
  ConflictResolution({
    required this.resolvedItem,
    required this.strategy,
    this.mergedFields = const [],
    this.conflicts = const [],
  });
}

/// 冲突解决�?/// 处理本地和服务器数据同步时的冲突
class ConflictResolver {
  /// 默认解决策略
  final ConflictStrategy defaultStrategy;
  
  /// 特定类型的解决策�?  final Map<String, ConflictStrategy> _typeStrategies = {};
  
  ConflictResolver({
    this.defaultStrategy = ConflictStrategy.merge,
  });
  
  /// 设置特定类型的解决策�?  void setStrategyForType(String type, ConflictStrategy strategy) {
    _typeStrategies[type] = strategy;
  }
  
  /// 获取特定类型的解决策�?  ConflictStrategy getStrategyForType(String type) {
    return _typeStrategies[type] ?? defaultStrategy;
  }
  
  /// 自动解决冲突
  Future<SyncItem> resolve(
    SyncConflict conflict,
    ConflictStrategy strategy,
  ) async {
    final resolution = await resolveWithDetails(conflict, strategy);
    return resolution.resolvedItem;
  }
  
  /// 解决冲突并返回详细信�?  Future<ConflictResolution> resolveWithDetails(
    SyncConflict conflict,
    ConflictStrategy strategy,
  ) async {
    // 获取该类型的特定策略（如果有�?    final effectiveStrategy = getStrategyForType(conflict.local.type);
    final useStrategy = strategy == ConflictStrategy.merge 
        ? effectiveStrategy 
        : strategy;
    
    switch (useStrategy) {
      case ConflictStrategy.localWins:
        return ConflictResolution(
          resolvedItem: conflict.local,
          strategy: ConflictStrategy.localWins,
        );
        
      case ConflictStrategy.serverWins:
        return ConflictResolution(
          resolvedItem: conflict.server,
          strategy: ConflictStrategy.serverWins,
        );
        
      case ConflictStrategy.merge:
        return _merge(conflict);
        
      case ConflictStrategy.manual:
        throw ManualResolutionRequiredException(conflict);
    }
  }
  
  /// 合并数据
  ConflictResolution _merge(SyncConflict conflict) {
    final mergedData = <String, dynamic>{};
    final mergedFields = <String>[];
    final conflicts = <String>[];
    
    final localData = conflict.local.data;
    final serverData = conflict.server.data;
    
    // 收集所有字�?    final allKeys = <String>{
      ...localData.keys,
      ...serverData.keys,
    };
    
    for (final key in allKeys) {
      final localValue = localData[key];
      final serverValue = serverData[key];
      
      if (localValue == null && serverValue == null) {
        continue;
      } else if (localValue == null) {
        // 字段只存在于服务�?        mergedData[key] = serverValue;
        mergedFields.add(key);
      } else if (serverValue == null) {
        // 字段只存在于本地
        mergedData[key] = localValue;
        mergedFields.add(key);
      } else if (localValue == serverValue) {
        // 两边值相�?        mergedData[key] = localValue;
      } else {
        // 两边都有值但不同，选择较新�?        if (conflict.local.timestamp.isAfter(conflict.server.timestamp)) {
          mergedData[key] = localValue;
          mergedFields.add(key);
        } else {
          mergedData[key] = serverValue;
          mergedFields.add(key);
        }
        conflicts.add(key);
      }
    }
    
    return ConflictResolution(
      resolvedItem: SyncItem(
        id: conflict.local.id,
        type: conflict.local.type,
        data: mergedData,
        timestamp: DateTime.now(),
        operation: conflict.local.operation,
      ),
      strategy: ConflictStrategy.merge,
      mergedFields: mergedFields,
      conflicts: conflicts,
    );
  }
  
  /// 智能合并（基于字段级别的时间戳）
  ConflictResolution smartMerge(
    SyncConflict conflict,
    Map<String, DateTime> localFieldTimestamps,
    Map<String, DateTime> serverFieldTimestamps,
  ) {
    final mergedData = <String, dynamic>{};
    final mergedFields = <String>[];
    
    final localData = conflict.local.data;
    final serverData = conflict.server.data;
    
    final allKeys = <String>{
      ...localData.keys,
      ...serverData.keys,
    };
    
    for (final key in allKeys) {
      final localValue = localData[key];
      final serverValue = serverData[key];
      final localTime = localFieldTimestamps[key];
      final serverTime = serverFieldTimestamps[key];
      
      if (localValue == null && serverValue == null) {
        continue;
      } else if (localValue == null) {
        mergedData[key] = serverValue;
        mergedFields.add(key);
      } else if (serverValue == null) {
        mergedData[key] = localValue;
        mergedFields.add(key);
      } else if (localValue == serverValue) {
        mergedData[key] = localValue;
      } else {
        // 基于字段级别的时间戳决定
        if (localTime != null && serverTime != null) {
          if (localTime.isAfter(serverTime)) {
            mergedData[key] = localValue;
          } else {
            mergedData[key] = serverValue;
          }
        } else {
          // 回退到全局时间�?          if (conflict.local.timestamp.isAfter(conflict.server.timestamp)) {
            mergedData[key] = localValue;
          } else {
            mergedData[key] = serverValue;
          }
        }
        mergedFields.add(key);
      }
    }
    
    return ConflictResolution(
      resolvedItem: SyncItem(
        id: conflict.local.id,
        type: conflict.local.type,
        data: mergedData,
        timestamp: DateTime.now(),
        operation: conflict.local.operation,
      ),
      strategy: ConflictStrategy.merge,
      mergedFields: mergedFields,
    );
  }
  
  /// 批量解决冲突
  Future<List<ConflictResolution>> resolveBatch(
    List<SyncConflict> conflicts,
    ConflictStrategy strategy,
  ) async {
    final results = <ConflictResolution>[];
    
    for (final conflict in conflicts) {
      try {
        final resolution = await resolveWithDetails(conflict, strategy);
        results.add(resolution);
      } on ManualResolutionRequiredException {
        // 手动解决的冲突暂时跳�?        continue;
      }
    }
    
    return results;
  }
  
  /// 获取冲突差异
  Map<String, ConflictDiff> getDiff(SyncConflict conflict) {
    final diffs = <String, ConflictDiff>{};
    
    final localData = conflict.local.data;
    final serverData = conflict.server.data;
    
    final allKeys = <String>{
      ...localData.keys,
      ...serverData.keys,
    };
    
    for (final key in allKeys) {
      final localValue = localData[key];
      final serverValue = serverData[key];
      
      if (localValue != serverValue) {
        diffs[key] = ConflictDiff(
          field: key,
          localValue: localValue,
          serverValue: serverValue,
        );
      }
    }
    
    return diffs;
  }
}

/// 冲突差异
class ConflictDiff {
  final String field;
  final dynamic localValue;
  final dynamic serverValue;
  
  ConflictDiff({
    required this.field,
    this.localValue,
    this.serverValue,
  });
  
  bool get hasLocalValue => localValue != null;
  bool get hasServerValue => serverValue != null;
  bool get isAdded => localValue == null && serverValue != null;
  bool get isRemoved => localValue != null && serverValue == null;
  bool get isModified => localValue != null && serverValue != null;
}

/// 需要手动解决冲突的异常
class ManualResolutionRequiredException implements Exception {
  final SyncConflict conflict;
  
  ManualResolutionRequiredException(this.conflict);
  
  @override
  String toString() => '需要手动解决冲�? ${conflict.local.id}';
}
