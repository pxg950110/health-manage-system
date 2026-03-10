import 'package:intl/intl.dart';
import 'package:flutter/material.dart';

/// 地区格式化工具类
/// 
/// 提供日期、时间、数字、货币等的本地化格式化功能
class LocaleFormatting {
  LocaleFormatting._();
  
  // ==================== 日期格式化 ====================
  
  /// 格式化日期（年月日）
  /// 
  /// [date] - 要格式化的日期
  /// [locale] - 语言区域设置
  /// 返回格式化后的日期字符串
  static String formatDate(DateTime date, Locale locale) {
    final format = DateFormat.yMMMd(locale.toString());
    return format.format(date);
  }
  
  /// 格式化日期（年月日，完整格式）
  /// 
  /// [date] - 要格式化的日期
  /// [locale] - 语言区域设置
  static String formatDateLong(DateTime date, Locale locale) {
    final format = DateFormat.yMMMMd(locale.toString());
    return format.format(date);
  }
  
  /// 格式化日期（短格式）
  /// 
  /// [date] - 要格式化的日期
  /// [locale] - 语言区域设置
  static String formatDateShort(DateTime date, Locale locale) {
    final format = DateFormat.yMd(locale.toString());
    return format.format(date);
  }
  
  // ==================== 时间格式化 ====================
  
  /// 格式化时间（时:分）
  /// 
  /// [time] - 要格式化的时间
  /// [locale] - 语言区域设置
  static String formatTime(DateTime time, Locale locale) {
    final format = DateFormat.Hm(locale.toString());
    return format.format(time);
  }
  
  /// 格式化时间（时:分:秒）
  /// 
  /// [time] - 要格式化的时间
  /// [locale] - 语言区域设置
  static String formatTimeWithSeconds(DateTime time, Locale locale) {
    final format = DateFormat.Hms(locale.toString());
    return format.format(time);
  }
  
  /// 格式化时间（12小时制）
  /// 
  /// [time] - 要格式化的时间
  /// [locale] - 语言区域设置
  static String formatTime12Hour(DateTime time, Locale locale) {
    final format = DateFormat.jm(locale.toString());
    return format.format(time);
  }
  
  // ==================== 日期时间格式化 ====================
  
  /// 格式化日期时间
  /// 
  /// [dateTime] - 要格式化的日期时间
  /// [locale] - 语言区域设置
  static String formatDateTime(DateTime dateTime, Locale locale) {
    final format = DateFormat.yMMMd(locale.toString()).add_Hm();
    return format.format(dateTime);
  }
  
  /// 格式化日期时间（完整格式）
  /// 
  /// [dateTime] - 要格式化的日期时间
  /// [locale] - 语言区域设置
  static String formatDateTimeLong(DateTime dateTime, Locale locale) {
    final format = DateFormat.yMMMMd(locale.toString()).add_Hms();
    return format.format(dateTime);
  }
  
  /// 格式化日期时间（自定义格式）
  /// 
  /// [dateTime] - 要格式化的日期时间
  /// [locale] - 语言区域设置
  /// [pattern] - 自定义格式模式
  static String formatDateTimeCustom(
    DateTime dateTime,
    Locale locale,
    String pattern,
  ) {
    final format = DateFormat(pattern, locale.toString());
    return format.format(dateTime);
  }
  
  // ==================== 相对时间格式化 ====================
  
  /// 格式化相对时间（例如：3天前、2小时后）
  /// 
  /// [dateTime] - 要格式化的日期时间
  /// [locale] - 语言区域设置
  /// [reference] - 参考时间（默认为当前时间）
  static String formatRelative(
    DateTime dateTime,
    Locale locale, {
    DateTime? reference,
  }) {
    final now = reference ?? DateTime.now();
    final difference = dateTime.difference(now);
    
    if (difference.inDays > 0) {
      if (difference.inDays == 1) {
        return locale.languageCode == 'zh' ? '明天' : 'Tomorrow';
      } else if (difference.inDays < 7) {
        return locale.languageCode == 'zh'
            ? '${difference.inDays}天后'
            : 'In ${difference.inDays} days';
      }
    } else if (difference.inDays < 0) {
      if (difference.inDays == -1) {
        return locale.languageCode == 'zh' ? '昨天' : 'Yesterday';
      } else if (difference.inDays > -7) {
        return locale.languageCode == 'zh'
            : '${-difference.inDays}天前'
            : '${-difference.inDays} days ago';
      }
    } else {
      // 今天
      if (difference.inHours > 0) {
        return locale.languageCode == 'zh'
            ? '${difference.inHours}小时后'
            : 'In ${difference.inHours} hours';
      } else if (difference.inHours < 0) {
        return locale.languageCode == 'zh'
            ? '${-difference.inHours}小时前'
            : '${-difference.inHours} hours ago';
      } else if (difference.inMinutes > 0) {
        return locale.languageCode == 'zh'
            ? '${difference.inMinutes}分钟后'
            : 'In ${difference.inMinutes} minutes';
      } else if (difference.inMinutes < 0) {
        return locale.languageCode == 'zh'
            ? '${-difference.inMinutes}分钟前'
            : '${-difference.inMinutes} minutes ago';
      } else {
        return locale.languageCode == 'zh' ? '刚刚' : 'Just now';
      }
    }
    
    // 超过7天，使用日期格式
    return formatDate(dateTime, locale);
  }
  
  // ==================== 星期格式化 ====================
  
  /// 格式化星期
  /// 
  /// [date] - 日期
  /// [locale] - 语言区域设置
  static String formatWeekday(DateTime date, Locale locale) {
    final format = DateFormat.EEEE(locale.toString());
    return format.format(date);
  }
  
  /// 格式化星期（短格式）
  /// 
  /// [date] - 日期
  /// [locale] - 语言区域设置
  static String formatWeekdayShort(DateTime date, Locale locale) {
    final format = DateFormat.E(locale.toString());
    return format.format(date);
  }
  
  // ==================== 数字格式化 ====================
  
  /// 格式化数字（带千位分隔符）
  /// 
  /// [number] - 要格式化的数字
  /// [locale] - 语言区域设置
  static String formatNumber(num number, Locale locale) {
    final format = NumberFormat.decimalPattern(locale.toString());
    return format.format(number);
  }
  
  /// 格式化数字（指定小数位数）
  /// 
  /// [number] - 要格式化的数字
  /// [locale] - 语言区域设置
  /// [decimalDigits] - 小数位数
  static String formatNumberWithDecimals(
    num number,
    Locale locale, {
    int decimalDigits = 2,
  }) {
    final format = NumberFormat.decimalPatternDigits(
      locale: locale.toString(),
      decimalDigits: decimalDigits,
    );
    return format.format(number);
  }
  
  /// 格式化紧凑数字（例如：1.2K, 3.5M）
  /// 
  /// [number] - 要格式化的数字
  /// [locale] - 语言区域设置
  static String formatCompactNumber(num number, Locale locale) {
    final format = NumberFormat.compact(locale.toString());
    return format.format(number);
  }
  
  // ==================== 货币格式化 ====================
  
  /// 格式化货币
  /// 
  /// [amount] - 金额
  /// [locale] - 语言区域设置
  /// [symbol] - 货币符号（默认为¥）
  static String formatCurrency(
    num amount,
    Locale locale, {
    String symbol = '¥',
  }) {
    final format = NumberFormat.currency(
      locale: locale.toString(),
      symbol: symbol,
    );
    return format.format(amount);
  }
  
  /// 格式化货币（指定小数位数）
  /// 
  /// [amount] - 金额
  /// [locale] - 语言区域设置
  /// [symbol] - 货币符号
  /// [decimalDigits] - 小数位数
  static String formatCurrencyWithDecimals(
    num amount,
    Locale locale, {
    String symbol = '¥',
    int decimalDigits = 2,
  }) {
    final format = NumberFormat.currency(
      locale: locale.toString(),
      symbol: symbol,
      decimalDigits: decimalDigits,
    );
    return format.format(amount);
  }
  
  /// 格式化人民币
  /// 
  /// [amount] - 金额
  /// [locale] - 语言区域设置
  static String formatCNY(num amount, Locale locale) {
    return formatCurrency(amount, locale, symbol: '¥');
  }
  
  /// 格式化美元
  /// 
  /// [amount] - 金额
  /// [locale] - 语言区域设置
  static String formatUSD(num amount, Locale locale) {
    return formatCurrency(amount, locale, symbol: '\$');
  }
  
  // ==================== 百分比格式化 ====================
  
  /// 格式化百分比
  /// 
  /// [value] - 百分比值（0-1之间的小数）
  /// [locale] - 语言区域设置
  static String formatPercentage(num value, Locale locale) {
    final format = NumberFormat.percentPattern(locale.toString());
    return format.format(value);
  }
  
  /// 格式化百分比（指定小数位数）
  /// 
  /// [value] - 百分比值（0-1之间的小数）
  /// [locale] - 语言区域设置
  /// [decimalDigits] - 小数位数
  static String formatPercentageWithDecimals(
    num value,
    Locale locale, {
    int decimalDigits = 2,
  }) {
    final format = NumberFormat.decimalPercentPattern(
      locale: locale.toString(),
      decimalDigits: decimalDigits,
    );
    return format.format(value);
  }
  
  // ==================== 特殊格式化 ====================
  
  /// 格式化文件大小
  /// 
  /// [bytes] - 字节数
  /// [locale] - 语言区域设置
  static String formatFileSize(num bytes, Locale locale) {
    if (bytes < 1024) {
      return '$bytes B';
    } else if (bytes < 1024 * 1024) {
      return '${formatNumberWithDecimals(bytes / 1024, locale, decimalDigits: 2)} KB';
    } else if (bytes < 1024 * 1024 * 1024) {
      return '${formatNumberWithDecimals(bytes / (1024 * 1024), locale, decimalDigits: 2)} MB';
    } else {
      return '${formatNumberWithDecimals(bytes / (1024 * 1024 * 1024), locale, decimalDigits: 2)} GB';
    }
  }
  
  /// 格式化手机号码（带分隔符）
  /// 
  /// [phone] - 手机号码
  /// [locale] - 语言区域设置
  static String formatPhoneNumber(String phone, Locale locale) {
    if (locale.languageCode == 'zh') {
      // 中文格式：138 8888 8888
      if (phone.length == 11) {
        return '${phone.substring(0, 3)} ${phone.substring(3, 7)} ${phone.substring(7)}';
      }
    }
    // 默认格式：+1 (888) 888-8888
    return phone;
  }
  
  /// 格式化银行卡号（每4位一组）
  /// 
  /// [cardNumber] - 银行卡号
  static String formatBankCard(String cardNumber) {
    final buffer = StringBuffer();
    for (var i = 0; i < cardNumber.length; i++) {
      if (i > 0 && i % 4 == 0) {
        buffer.write(' ');
      }
      buffer.write(cardNumber[i]);
    }
    return buffer.toString();
  }
  
  /// 格式化身份证号（带分隔符）
  /// 
  /// [idCard] - 身份证号
  static String formatIdCard(String idCard) {
    if (idCard.length == 18) {
      return '${idCard.substring(0, 6)} ${idCard.substring(6, 14)} ${idCard.substring(14)}';
    } else if (idCard.length == 15) {
      return '${idCard.substring(0, 6)} ${idCard.substring(6, 12)} ${idCard.substring(12)}';
    }
    return idCard;
  }
  
  // ==================== 月份和年份格式化 ====================
  
  /// 格式化月份和年份
  /// 
  /// [date] - 日期
  /// [locale] - 语言区域设置
  static String formatMonthYear(DateTime date, Locale locale) {
    final format = DateFormat.yMMMM(locale.toString());
    return format.format(date);
  }
  
  /// 格式化年份
  /// 
  /// [date] - 日期
  /// [locale] - 语言区域设置
  static String formatYear(DateTime date, Locale locale) {
    final format = DateFormat.y(locale.toString());
    return format.format(date);
  }
  
  // ==================== 解析函数 ====================
  
  /// 解析日期字符串
  /// 
  /// [dateString] - 日期字符串
  /// [locale] - 语言区域设置
  /// [pattern] - 格式模式
  static DateTime? parseDate(
    String dateString,
    Locale locale, {
    String? pattern,
  }) {
    try {
      if (pattern != null) {
        final format = DateFormat(pattern, locale.toString());
        return format.parse(dateString);
      }
      final format = DateFormat.yMMMd(locale.toString());
      return format.parse(dateString);
    } catch (e) {
      return null;
    }
  }
  
  /// 解析数字字符串
  /// 
  /// [numberString] - 数字字符串
  /// [locale] - 语言区域设置
  static num? parseNumber(String numberString, Locale locale) {
    try {
      final format = NumberFormat.decimalPattern(locale.toString());
      return format.parse(numberString);
    } catch (e) {
      return null;
    }
  }
}
