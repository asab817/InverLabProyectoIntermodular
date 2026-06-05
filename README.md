# InverLab - Asistente Financiero Integral

InverLab es una plataforma de gestión financiera personal desarrollada como Proyecto Intermodular. La aplicación permite a los usuarios centralizar el seguimiento de sus ingresos y gastos, realizar simulaciones de ahorro basadas en interés compuesto y recibir asesoramiento financiero personalizado mediante la integración de modelos de lenguaje natural (IA).

## Arquitectura y Tecnologías
El proyecto sigue el patrón de arquitectura MVVM (Model-View-ViewModel) para garantizar la separación de responsabilidades y la escalabilidad del código.

* **Lenguaje:** Kotlin
* **Interfaz de Usuario:** Jetpack Compose (Material Design 3)
* **Persistencia de datos:** Room Database (Gestión de datos locales)
* **Autenticación:** Firebase Authentication
* **Inteligencia Artificial:** Integración con Gemini API (vía Groq Cloud - Llama 3)
* **Internacionalización:** Soporte multi-idioma y sistema de conversión dinámica de divisas (EUR, USD, GBP, JPY)

## Funcionalidades Principales

1. **Gestión de Movimientos:** Registro persistente de ingresos y gastos con visualización reactiva del saldo disponible.
2. **Sistema de Localización y Divisas:** Implementación de un motor de conversión global que permite al usuario visualizar su patrimonio en diferentes divisas, manteniendo los datos base en una unidad estándar para la integridad de la base de datos.
3. **Simulador de Inversiones:** Calculadora de interés compuesto con representación gráfica dinámica mediante el componente Canvas de Compose.
4. **Asesoría Inteligente:** Interfaz de chat integrada con IA capaz de contextualizar las respuestas basándose en el estado financiero actual del usuario (saldo y gastos mensuales), adaptando el idioma de respuesta a la configuración de la aplicación.
5. **Seguridad y Reportes:** Protección mediante biometría y funcionalidad de exportación de extractos a formato PDF.

## Consideraciones sobre el Repositorio

### Nota sobre Seguridad
Durante el proceso de desarrollo, el repositorio ha sido sometido a las políticas de seguridad de GitHub (Push Protection). Con el fin de prevenir la exposición de credenciales sensibles, se han bloqueado los commits que contenían claves de API. Esta medida garantiza que el repositorio cumpla con los estándares de seguridad exigidos. El historial de commits refleja las correcciones realizadas para asegurar el código y proteger los secretos de acceso a servicios externos.

## Instrucciones de Instalación
1. Clonar el repositorio.
2. Configurar las credenciales necesarias (API Keys) en el archivo `local.properties` para evitar su exposición.
3. Compilar el proyecto utilizando Android Studio (versión compatible con Gradle 8.x).
4. Asegurar que las dependencias de Firebase estén correctamente configuradas en el archivo `google-services.json`.

---

## Estructura del Proyecto
* `presentation/`: Contiene las capas de UI y los ViewModels que gestionan el estado de las pantallas.
* `domain/`: Contiene los modelos de datos de la aplicación.
* `data/`: Implementación de la capa de acceso a datos mediante la librería Room.
* `ui/theme/`: Configuración unificada de estilos, colores y tipografías basada en MaterialTheme.
