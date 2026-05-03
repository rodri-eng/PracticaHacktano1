

























## ⚙️ Implementación Asíncrona (Flujo de IA y Correos)

El endpoint de resúmenes (`POST /sales/summary/weekly`) está diseñado para no bloquear el hilo principal, cumpliendo con la regla de respuesta inmediata (202 Accepted). El flujo es el siguiente:

1. **Recepción:** El `SummaryController` recibe la petición, genera un `requestId` y publica un `ReportRequestedEvent` usando `ApplicationEventPublisher`. Retorna `202 Accepted` al instante.
2. **Procesamiento en Background:** La clase `ReportListener`, anotada con `@Async` y `@EventListener`, detecta el evento en un hilo separado.
3. **Integración con GitHub Models:** Se utiliza `azure-ai-inference` para enviar los datos agregados al modelo LLM configurado, exigiéndole un resumen conciso de máximo 120 palabras.
4. **Notificación:** Una vez obtenida la respuesta de la IA, `JavaMailSender` despacha el correo al destinatario final.

### Cómo ejecutar la validación (Postman)
Importa el archivo `Oreo_Insight_Factory.postman_collection.json` incluido en el repositorio. Ejecuta la colección en orden (o usa el "Run Collection" de Postman) para validar el flujo completo de autenticación JWT, restricción por sucursales y la petición asíncrona.