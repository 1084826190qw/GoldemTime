-- Script para agregar campos de límites semanales a la tabla existente
-- Ejecuta este script en Supabase SQL Editor si ya tienes la base de datos creada

-- Agregar columnas de límites diarios por día de la semana
ALTER TABLE bd_tiktok_usuarios
ADD COLUMN IF NOT EXISTS limite_lunes INTEGER DEFAULT 60 CHECK (limite_lunes >= 5 AND limite_lunes <= 180),
ADD COLUMN IF NOT EXISTS limite_martes INTEGER DEFAULT 60 CHECK (limite_martes >= 5 AND limite_martes <= 180),
ADD COLUMN IF NOT EXISTS limite_miercoles INTEGER DEFAULT 60 CHECK (limite_miercoles >= 5 AND limite_miercoles <= 180),
ADD COLUMN IF NOT EXISTS limite_jueves INTEGER DEFAULT 60 CHECK (limite_jueves >= 5 AND limite_jueves <= 180),
ADD COLUMN IF NOT EXISTS limite_viernes INTEGER DEFAULT 60 CHECK (limite_viernes >= 5 AND limite_viernes <= 180),
ADD COLUMN IF NOT EXISTS limite_sabado INTEGER DEFAULT 60 CHECK (limite_sabado >= 5 AND limite_sabado <= 180),
ADD COLUMN IF NOT EXISTS limite_domingo INTEGER DEFAULT 60 CHECK (limite_domingo >= 5 AND limite_domingo <= 180);

-- Actualizar los valores existentes que puedan ser NULL
UPDATE bd_tiktok_usuarios
SET 
    limite_lunes = COALESCE(limite_lunes, 60),
    limite_martes = COALESCE(limite_martes, 60),
    limite_miercoles = COALESCE(limite_miercoles, 60),
    limite_jueves = COALESCE(limite_jueves, 60),
    limite_viernes = COALESCE(limite_viernes, 60),
    limite_sabado = COALESCE(limite_sabado, 60),
    limite_domingo = COALESCE(limite_domingo, 60);

