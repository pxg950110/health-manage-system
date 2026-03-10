import 'package:dio/dio.dart';
import 'package:retrofit/retrofit.dart';
import '../../features/appointment/models/doctor.dart';
import '../../features/appointment/models/doctor_schedule.dart';

part 'doctor_api.g.dart';

@RestApi()
abstract class DoctorApi {
  factory DoctorApi(Dio dio, {String baseUrl}) = _DoctorApi;

  @GET('/departments/{departmentId}/doctors')
  Future<HttpResponse<List<Doctor>>> getDoctorsByDepartment(
    @Path('departmentId') String departmentId, {
    @Query('page') int? page,
    @Query('size') int? size,
  });

  @GET('/doctors/{id}')
  Future<HttpResponse<Doctor>> getDoctorById(@Path('id') String id);

  @GET('/doctors/{id}/schedule')
  Future<HttpResponse<DoctorSchedule>> getDoctorSchedule(
    @Path('id') String doctorId, {
    @Query('startDate') String? startDate,
    @Query('endDate') String? endDate,
  });

  @GET('/doctors/search')
  Future<HttpResponse<List<Doctor>>> searchDoctors(
    @Query('keyword') String keyword,
  );
}
