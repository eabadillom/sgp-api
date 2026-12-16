# SGP-API
API para el Sistema de Gestión de Personal

## Recursos disponibles

### FP-Client
* /fp-client/empleado
* /fp-client/empleado/numero

#### Notificación SGP
* /fp-client/enviar/notificacion

### Gestion
* /gestion/{numero}/fotografia
* /gestion/{numero}/biometrico
* /gestion/empleado

### Movil
* /movil/sesiones
* /movil/sesiones/verificar
* /movil/sesiones/logout
* /movil/sesiones/cambiar-password

#### Incapacidades
* /movil/incapacidades (Get)
* /movil/incapacidades/{id}
* /movil/incapacidades/{numEmpleado}
* /movil/incapacidades/tipos-incapacidades
* /movil/incapacidades/control-incapacidades
* /movil/incapacidades/riesgos-trabajos
* /movil/incapacidades/tipos-riesgos
* /movil/incapacidades (Post)

#### Incidencias
* /movil/incidencias
* /movil/incidencias/{id} (Get)
* /movil/incidencias/{id} (Patch)

#### Notificación Movil
* /movil/generar/notificacion

#### Registro de asistencia
* /movil/asistencias/{id} (Get)
* /movil/asistencias/{id} (Patch)
* /movil/asistencias/por-empresa-planta

#### Solicitudes
* /movil/solicitudes/{id}

#### Empleados
* /movil/empleado/{numero}

#### Sistema
* /movil/sistema/{usename}

#### Dispositivos moviles
* /movil/dispositivos/verificaciones
* /movil/dispositivos/cambiarPassword

#### Plantas
* /movil/plantas

#### Empresas
* /movil/empresas

#### Estatus Asistencia
* /movil/asistencias/estatus

#### Empleado Asistencias
* /movil/asistencias/por-empresa-planta
* /movil/asistencias/{id}/empleado

