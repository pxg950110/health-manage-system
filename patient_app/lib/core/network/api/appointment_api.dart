import 'package:dio/dio.dart';
import 'package:retrofit/retrofit.dart';
import '../../features/appointment/models/appointment.dart';
import '../../features/appointment/models/create_appointment_request.dart';

part 'appointment_api.g.dart';

@RestApi()
abstract class AppointmentApi {
  factory AppointmentApi(Dio dio, {String baseUrl}) = _AppointmentApi;

  @GET('/appointments')
  Future<HttpResponse<List<Appointment>>> getAppointments({
    @Query('patientId') String? patientId,
    @Query('status') String? status,
    @Query('page') int? page,
    @Query('size') int? size,
  });

  @GET('/appointments/{id}')
  Future<HttpResponse<Appointment>> getAppointmentById(@Path('id') String id);

  @POST('/appointments')
  Future<HttpResponse<Appointment>> createAppointment(
    @Body() CreateAppointmentRequest request,
  );

  @PUT('/appointments/{id}/cancel')
  Future<HttpResponse<Appointment>> cancelAppointment(
    @Path('id') String id,
    @Body() CancelAppointmentRequest request,
  );

  @GET('/appointments/check-available')
  Future<HttpResponse<bool>> checkTimeSlotAvailable({
    @Query('doctorId') required String doctorId,
    @Query('date') required String date,
    @Query('timeSlotId') required String timeSlotId,
  });
}
