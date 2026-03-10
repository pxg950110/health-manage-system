import 'package:dio/dio.dart';
import 'package:retrofit/retrofit.dart';
import '../../features/appointment/models/department.dart';

part 'department_api.g.dart';

@RestApi()
abstract class DepartmentApi {
  factory DepartmentApi(Dio dio, {String baseUrl}) = _DepartmentApi;

  @GET('/hospitals/{hospitalId}/departments')
  Future<HttpResponse<List<Department>>> getDepartmentsByHospital(
    @Path('hospitalId') String hospitalId, {
    @Query('category') String? category,
  });

  @GET('/departments/{id}')
  Future<HttpResponse<Department>> getDepartmentById(@Path('id') String id);

  @GET('/hospitals/{hospitalId}/departments/categories')
  Future<HttpResponse<List<String>>> getDepartmentCategories(
    @Path('hospitalId') String hospitalId,
  );
}
