# Instrucciones para Crear la Base de Datos en Supabase

## Pasos para ejecutar el script SQL

1. **Accede a tu proyecto de Supabase**
   - Ve a https://supabase.com/dashboard
   - Selecciona tu proyecto: `nxotzjuxpkhrixeatwtv`

2. **Abre el SQL Editor**
   - En el menú lateral izquierdo, haz clic en "SQL Editor"
   - O ve directamente a: https://supabase.com/dashboard/project/nxotzjuxpkhrixeatwtv/sql

3. **Crea una nueva query**
   - Haz clic en el botón "New query" o "+"

4. **Copia y pega el script SQL**
   - Abre el archivo `supabase_schema.sql` que está en la raíz del proyecto
   - Copia TODO el contenido
   - Pégalo en el editor SQL de Supabase

5. **Ejecuta el script**
   - Haz clic en el botón "Run" (o presiona Ctrl+Enter / Cmd+Enter)
   - Espera a que termine la ejecución

6. **Verifica que las tablas se crearon**
   - Ve a "Table Editor" en el menú lateral
   - Deberías ver las siguientes tablas:
     - `bd_tiktok_usuarios`
     - `bd_tiktok_estadisticas_uso`
     - `bd_tiktok_logros`
     - `bd_tiktok_logros_usuario`
     - `bd_tiktok_actividades`
     - `bd_tiktok_actividades_usuario`
     - `bd_tiktok_metas`

## Datos iniciales

El script SQL incluye:
- **8 logros iniciales** que los usuarios pueden desbloquear
- **10 actividades alternativas** que los usuarios pueden realizar

## Notas importantes

### Row Level Security (RLS)
El script habilita RLS en todas las tablas. Las políticas básicas permiten:
- Los usuarios pueden ver y modificar solo sus propios datos
- Todos pueden ver los logros y actividades disponibles
- El rol `service_role` tiene acceso completo

### Ajustar políticas de seguridad (Opcional)
Si necesitas ajustar las políticas de seguridad:
1. Ve a "Authentication" > "Policies" en Supabase
2. O modifica las políticas directamente en el SQL Editor

### Si tienes problemas

**Error: "relation already exists"**
- Esto significa que algunas tablas ya existen
- Puedes ejecutar el script completo (incluye DROP TABLE) o comentar las líneas DROP TABLE si no quieres eliminar datos existentes

**Error de permisos**
- Asegúrate de tener permisos de administrador en el proyecto
- Verifica que estés usando la cuenta correcta

**Error de conexión**
- Verifica que la URL y API key sean correctas
- Revisa que el proyecto esté activo en Supabase

## Verificar que todo funciona

Después de ejecutar el script, puedes verificar:

1. **Tablas creadas**: Ve a Table Editor y confirma que todas las tablas existen
2. **Datos iniciales**: 
   - Ve a `bd_tiktok_logros` - deberías ver 8 logros
   - Ve a `bd_tiktok_actividades` - deberías ver 10 actividades
3. **Relaciones**: Verifica que las foreign keys estén correctas

## Siguiente paso

Una vez que la base de datos esté creada, la aplicación Android debería funcionar correctamente. Los repositorios ya están configurados para usar estas tablas.

