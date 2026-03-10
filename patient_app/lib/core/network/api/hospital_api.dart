import 'package:dio/dio.dart';
import 'package:retrofit/retrofit.dart';
import '../../features/appointment/models/hospital.dart';

part 'hospital_api.g.dart';

@RestApi()
abstract class HospitalApi {
  factory HospitalApi(Dio dio, {String baseUrl}) = _HospitalApi;

  @GET('/hospitals')
  Future<HttpResponse<List<Hospital>>> getHospitals({
    @Query('page') int? page,
    @Query('size') int? size,
    @Query('search') String? search,
    @Query('latitude') double? latitude,
    @Query('longitude') double? longitude,
  });

  @GET('/hospitals/{id}')
  Future<HttpResponse<Hospital>> getHospitalById(@Path('id') String id);

  @GET('/hospitals/nearby')
  Future<HttpResponse<List<Hospital>>> getNearbyHospitals({
    @Query('latitude') required double latitude,
    @Query('longitude') required double longitude,
    @Query('radius') double? radius,
  });

  @GET('/hospitals/search')
  Future<HttpResponse<List<Hospital>>> searchHospitals(
    @Query('keyword') String keyword,
  );
}
