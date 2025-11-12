-- Script SQL para crear la base de datos GoldemTime en Supabase
-- Basado en el ERD proporcionado

-- Eliminar tablas existentes si existen (cuidado en producción)
DROP TABLE IF EXISTS bd_tiktok_actividades_usuario CASCADE;
DROP TABLE IF EXISTS bd_tiktok_actividades CASCADE;
DROP TABLE IF EXISTS bd_tiktok_metas CASCADE;
DROP TABLE IF EXISTS bd_tiktok_logros_usuario CASCADE;
DROP TABLE IF EXISTS bd_tiktok_logros CASCADE;
DROP TABLE IF EXISTS bd_tiktok_estadisticas_uso CASCADE;
DROP TABLE IF EXISTS bd_tiktok_usuarios CASCADE;

-- Tabla de Usuarios
-- Nota: El campo 'contrasena' es nullable porque usamos Supabase Auth para autenticación
-- El campo 'auth_user_id' relaciona este registro con el usuario de Supabase Auth
CREATE TABLE bd_tiktok_usuarios (
    id SERIAL PRIMARY KEY,
    nombre_usuario VARCHAR(50) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    contrasena VARCHAR(255), -- Nullable porque Supabase Auth maneja las contraseñas
    auth_user_id UUID, -- ID del usuario en Supabase Auth (opcional, se puede usar email también)
    fecha_registro DATE NOT NULL DEFAULT CURRENT_DATE,
    limite_diario_minutos INTEGER DEFAULT 60,
    -- Límites diarios por día de la semana (5-180 minutos)
    limite_lunes INTEGER DEFAULT 60 CHECK (limite_lunes >= 5 AND limite_lunes <= 180),
    limite_martes INTEGER DEFAULT 60 CHECK (limite_martes >= 5 AND limite_martes <= 180),
    limite_miercoles INTEGER DEFAULT 60 CHECK (limite_miercoles >= 5 AND limite_miercoles <= 180),
    limite_jueves INTEGER DEFAULT 60 CHECK (limite_jueves >= 5 AND limite_jueves <= 180),
    limite_viernes INTEGER DEFAULT 60 CHECK (limite_viernes >= 5 AND limite_viernes <= 180),
    limite_sabado INTEGER DEFAULT 60 CHECK (limite_sabado >= 5 AND limite_sabado <= 180),
    limite_domingo INTEGER DEFAULT 60 CHECK (limite_domingo >= 5 AND limite_domingo <= 180),
    edad INTEGER,
    genero VARCHAR(20),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Índice para mejorar búsquedas por email
CREATE INDEX idx_usuarios_correo ON bd_tiktok_usuarios(correo);
CREATE INDEX idx_usuarios_auth_id ON bd_tiktok_usuarios(auth_user_id);

-- Tabla de Estadísticas de Uso
CREATE TABLE bd_tiktok_estadisticas_uso (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES bd_tiktok_usuarios(id) ON DELETE CASCADE,
    fecha DATE NOT NULL,
    minutos_uso INTEGER DEFAULT 0,
    veces_abierta INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(usuario_id, fecha)
);

-- Tabla de Logros
CREATE TABLE bd_tiktok_logros (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL,
    descripcion TEXT,
    puntos INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de Logros de Usuario (tabla intermedia)
CREATE TABLE bd_tiktok_logros_usuario (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES bd_tiktok_usuarios(id) ON DELETE CASCADE,
    logro_id INTEGER NOT NULL REFERENCES bd_tiktok_logros(id) ON DELETE CASCADE,
    fecha_desbloqueo DATE DEFAULT CURRENT_DATE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(usuario_id, logro_id)
);

-- Tabla de Actividades
CREATE TABLE bd_tiktok_actividades (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    categoria VARCHAR(50),
    duracion_minutos INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de Actividades de Usuario (tabla intermedia)
CREATE TABLE bd_tiktok_actividades_usuario (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES bd_tiktok_usuarios(id) ON DELETE CASCADE,
    actividad_id INTEGER NOT NULL REFERENCES bd_tiktok_actividades(id) ON DELETE CASCADE,
    fecha_realizacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    satisfaccion INTEGER CHECK (satisfaccion >= 1 AND satisfaccion <= 5),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de Metas
CREATE TABLE bd_tiktok_metas (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES bd_tiktok_usuarios(id) ON DELETE CASCADE,
    tipo VARCHAR(20) NOT NULL,
    minutos_objetivo INTEGER NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE,
    estado VARCHAR(20) DEFAULT 'pendiente',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Crear índices para mejorar el rendimiento
CREATE INDEX idx_estadisticas_usuario_fecha ON bd_tiktok_estadisticas_uso(usuario_id, fecha);
CREATE INDEX idx_estadisticas_fecha ON bd_tiktok_estadisticas_uso(fecha);
CREATE INDEX idx_logros_usuario ON bd_tiktok_logros_usuario(usuario_id);
CREATE INDEX idx_actividades_usuario ON bd_tiktok_actividades_usuario(usuario_id);
CREATE INDEX idx_actividades_fecha ON bd_tiktok_actividades_usuario(fecha_realizacion);
CREATE INDEX idx_metas_usuario ON bd_tiktok_metas(usuario_id);
CREATE INDEX idx_metas_estado ON bd_tiktok_metas(estado);

-- Habilitar Row Level Security (RLS) en Supabase
ALTER TABLE bd_tiktok_usuarios ENABLE ROW LEVEL SECURITY;
ALTER TABLE bd_tiktok_estadisticas_uso ENABLE ROW LEVEL SECURITY;
ALTER TABLE bd_tiktok_logros ENABLE ROW LEVEL SECURITY;
ALTER TABLE bd_tiktok_logros_usuario ENABLE ROW LEVEL SECURITY;
ALTER TABLE bd_tiktok_actividades ENABLE ROW LEVEL SECURITY;
ALTER TABLE bd_tiktok_actividades_usuario ENABLE ROW LEVEL SECURITY;
ALTER TABLE bd_tiktok_metas ENABLE ROW LEVEL SECURITY;

-- Políticas RLS básicas (ajusta según tus necesidades de seguridad)
-- Permitir a los usuarios ver y modificar solo sus propios datos

-- Política para usuarios (pueden ver y actualizar su propia información)
-- Usamos email para relacionar porque es más simple y funciona bien
CREATE POLICY "Users can view own data" ON bd_tiktok_usuarios
    FOR SELECT USING (
        correo = auth.jwt() ->> 'email' OR 
        auth_user_id = auth.uid() OR 
        auth.role() = 'service_role'
    );

CREATE POLICY "Users can update own data" ON bd_tiktok_usuarios
    FOR UPDATE USING (
        correo = auth.jwt() ->> 'email' OR 
        auth_user_id = auth.uid() OR 
        auth.role() = 'service_role'
    );

CREATE POLICY "Users can insert own data" ON bd_tiktok_usuarios
    FOR INSERT WITH CHECK (
        correo = auth.jwt() ->> 'email' OR 
        auth_user_id = auth.uid() OR 
        auth.role() = 'service_role'
    );

-- Política para estadísticas de uso
CREATE POLICY "Users can view own stats" ON bd_tiktok_estadisticas_uso
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM bd_tiktok_usuarios 
            WHERE bd_tiktok_usuarios.id = bd_tiktok_estadisticas_uso.usuario_id 
            AND (bd_tiktok_usuarios.correo = auth.jwt() ->> 'email' 
                 OR bd_tiktok_usuarios.auth_user_id = auth.uid())
        ) OR auth.role() = 'service_role'
    );

CREATE POLICY "Users can insert own stats" ON bd_tiktok_estadisticas_uso
    FOR INSERT WITH CHECK (
        EXISTS (
            SELECT 1 FROM bd_tiktok_usuarios 
            WHERE bd_tiktok_usuarios.id = bd_tiktok_estadisticas_uso.usuario_id 
            AND (bd_tiktok_usuarios.correo = auth.jwt() ->> 'email' 
                 OR bd_tiktok_usuarios.auth_user_id = auth.uid())
        ) OR auth.role() = 'service_role'
    );

CREATE POLICY "Users can update own stats" ON bd_tiktok_estadisticas_uso
    FOR UPDATE USING (
        EXISTS (
            SELECT 1 FROM bd_tiktok_usuarios 
            WHERE bd_tiktok_usuarios.id = bd_tiktok_estadisticas_uso.usuario_id 
            AND (bd_tiktok_usuarios.correo = auth.jwt() ->> 'email' 
                 OR bd_tiktok_usuarios.auth_user_id = auth.uid())
        ) OR auth.role() = 'service_role'
    );

-- Política para logros (todos pueden ver, pero solo pueden desbloquear los suyos)
CREATE POLICY "Anyone can view achievements" ON bd_tiktok_logros
    FOR SELECT USING (true);

CREATE POLICY "Users can view own achievements" ON bd_tiktok_logros_usuario
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM bd_tiktok_usuarios 
            WHERE bd_tiktok_usuarios.id = bd_tiktok_logros_usuario.usuario_id 
            AND (bd_tiktok_usuarios.correo = auth.jwt() ->> 'email' 
                 OR bd_tiktok_usuarios.auth_user_id = auth.uid())
        ) OR auth.role() = 'service_role'
    );

CREATE POLICY "Users can insert own achievements" ON bd_tiktok_logros_usuario
    FOR INSERT WITH CHECK (
        EXISTS (
            SELECT 1 FROM bd_tiktok_usuarios 
            WHERE bd_tiktok_usuarios.id = bd_tiktok_logros_usuario.usuario_id 
            AND (bd_tiktok_usuarios.correo = auth.jwt() ->> 'email' 
                 OR bd_tiktok_usuarios.auth_user_id = auth.uid())
        ) OR auth.role() = 'service_role'
    );

-- Política para actividades (todos pueden ver las actividades disponibles)
CREATE POLICY "Anyone can view activities" ON bd_tiktok_actividades
    FOR SELECT USING (true);

CREATE POLICY "Users can view own activities" ON bd_tiktok_actividades_usuario
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM bd_tiktok_usuarios 
            WHERE bd_tiktok_usuarios.id = bd_tiktok_actividades_usuario.usuario_id 
            AND (bd_tiktok_usuarios.correo = auth.jwt() ->> 'email' 
                 OR bd_tiktok_usuarios.auth_user_id = auth.uid())
        ) OR auth.role() = 'service_role'
    );

CREATE POLICY "Users can insert own activities" ON bd_tiktok_actividades_usuario
    FOR INSERT WITH CHECK (
        EXISTS (
            SELECT 1 FROM bd_tiktok_usuarios 
            WHERE bd_tiktok_usuarios.id = bd_tiktok_actividades_usuario.usuario_id 
            AND (bd_tiktok_usuarios.correo = auth.jwt() ->> 'email' 
                 OR bd_tiktok_usuarios.auth_user_id = auth.uid())
        ) OR auth.role() = 'service_role'
    );

-- Política para metas
CREATE POLICY "Users can view own goals" ON bd_tiktok_metas
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM bd_tiktok_usuarios 
            WHERE bd_tiktok_usuarios.id = bd_tiktok_metas.usuario_id 
            AND (bd_tiktok_usuarios.correo = auth.jwt() ->> 'email' 
                 OR bd_tiktok_usuarios.auth_user_id = auth.uid())
        ) OR auth.role() = 'service_role'
    );

CREATE POLICY "Users can insert own goals" ON bd_tiktok_metas
    FOR INSERT WITH CHECK (
        EXISTS (
            SELECT 1 FROM bd_tiktok_usuarios 
            WHERE bd_tiktok_usuarios.id = bd_tiktok_metas.usuario_id 
            AND (bd_tiktok_usuarios.correo = auth.jwt() ->> 'email' 
                 OR bd_tiktok_usuarios.auth_user_id = auth.uid())
        ) OR auth.role() = 'service_role'
    );

CREATE POLICY "Users can update own goals" ON bd_tiktok_metas
    FOR UPDATE USING (
        EXISTS (
            SELECT 1 FROM bd_tiktok_usuarios 
            WHERE bd_tiktok_usuarios.id = bd_tiktok_metas.usuario_id 
            AND (bd_tiktok_usuarios.correo = auth.jwt() ->> 'email' 
                 OR bd_tiktok_usuarios.auth_user_id = auth.uid())
        ) OR auth.role() = 'service_role'
    );

-- Insertar algunos logros iniciales
INSERT INTO bd_tiktok_logros (titulo, descripcion, puntos) VALUES
    ('Primer Paso', 'Has usado la aplicación por primera vez', 10),
    ('Día Limpio', 'Cumpliste tu límite diario por primera vez', 50),
    ('Semana Perfecta', 'Cumpliste tu límite todos los días de la semana', 200),
    ('Racha de 7 días', '7 días consecutivos cumpliendo tu límite', 150),
    ('Racha de 30 días', '30 días consecutivos cumpliendo tu límite', 500),
    ('Desconectado', 'No usaste TikTok por un día completo', 100),
    ('Equilibrio', 'Mantuviste el equilibrio durante una semana', 300),
    ('Libertad', 'No superaste tu límite durante un mes', 1000);

-- Insertar algunas actividades iniciales
INSERT INTO bd_tiktok_actividades (nombre, descripcion, categoria, duracion_minutos) VALUES
    ('Leer un libro', 'Disfruta de una buena lectura', 'Educación', 30),
    ('Salir a caminar', 'Da un paseo al aire libre', 'Ejercicio', 20),
    ('Hacer ejercicio', 'Actividad física de cualquier tipo', 'Ejercicio', 45),
    ('Meditar', 'Tómate un momento para relajarte', 'Bienestar', 15),
    ('Hablar con amigos', 'Pasa tiempo de calidad con tus seres queridos', 'Social', 60),
    ('Cocinar algo nuevo', 'Prepara una receta que siempre quisiste probar', 'Creatividad', 60),
    ('Escribir en un diario', 'Reflexiona sobre tu día', 'Bienestar', 20),
    ('Aprender algo nuevo', 'Toma un curso o tutorial', 'Educación', 45),
    ('Hacer manualidades', 'Crea algo con tus propias manos', 'Creatividad', 60),
    ('Limpiar y organizar', 'Ordena tu espacio personal', 'Productividad', 30);

-- Crear función para actualizar updated_at automáticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Crear triggers para actualizar updated_at
CREATE TRIGGER update_usuarios_updated_at BEFORE UPDATE ON bd_tiktok_usuarios
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_estadisticas_updated_at BEFORE UPDATE ON bd_tiktok_estadisticas_uso
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_metas_updated_at BEFORE UPDATE ON bd_tiktok_metas
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

