-- 1. Añadir soporte de imagen/miniatura a los ejercicios
ALTER TABLE exercises ADD COLUMN IF NOT EXISTS image_url VARCHAR(500);

-- 2. Asignar imágenes representativas a los ejercicios iniciales de V2
UPDATE exercises SET image_url = 'https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?auto=format&fit=crop&w=400&q=80' WHERE muscle_group = 'CHEST' AND image_url IS NULL;
UPDATE exercises SET image_url = 'https://images.unsplash.com/photo-1603287681836-b174ce5074c2?auto=format&fit=crop&w=400&q=80' WHERE muscle_group = 'BACK' AND image_url IS NULL;
UPDATE exercises SET image_url = 'https://images.unsplash.com/photo-1574680096145-d05b474e2155?auto=format&fit=crop&w=400&q=80' WHERE muscle_group = 'LEGS' AND image_url IS NULL;
UPDATE exercises SET image_url = 'https://images.unsplash.com/photo-1581009146145-b5ef050c2e1e?auto=format&fit=crop&w=400&q=80' WHERE muscle_group = 'SHOULDERS' AND image_url IS NULL;
UPDATE exercises SET image_url = 'https://images.unsplash.com/photo-1583454110551-21f2fa2afe61?auto=format&fit=crop&w=400&q=80' WHERE muscle_group = 'ARMS' AND image_url IS NULL;
UPDATE exercises SET image_url = 'https://images.unsplash.com/photo-1517836357463-d25dfeac3438?auto=format&fit=crop&w=400&q=80' WHERE muscle_group = 'CORE' AND image_url IS NULL;

-- 3. Insertar los 12 nuevos ejercicios verificando que no existan previamente
INSERT INTO exercises (name, muscle_group, description, image_url)
SELECT * FROM (VALUES
                   ('Sentadilla Hack', 'LEGS', 'Sentadilla guiada en máquina Hack con énfasis en cuádriceps', 'https://images.unsplash.com/photo-1574680096145-d05b474e2155?auto=format&fit=crop&w=400&q=80'),
                   ('Curl Bayesian', 'ARMS', 'Curl de bíceps en polea baja de espaldas para máximo estiramiento', 'https://images.unsplash.com/photo-1583454110551-21f2fa2afe61?auto=format&fit=crop&w=400&q=80'),
                   ('Curl Alterno con Mancuerna', 'ARMS', 'Flexión de codo alterna con supinación de muñeca', 'https://images.unsplash.com/photo-1583454110551-21f2fa2afe61?auto=format&fit=crop&w=400&q=80'),
                   ('Curl Femoral Sentado', 'LEGS', 'Flexión de rodilla en máquina enfocada en isquiosurales', 'https://images.unsplash.com/photo-1574680096145-d05b474e2155?auto=format&fit=crop&w=400&q=80'),
                   ('Peck Deck', 'CHEST', 'Aperturas en máquina contractora para aislamiento pectoral', 'https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?auto=format&fit=crop&w=400&q=80'),
                   ('Press Plano en Máquina', 'CHEST', 'Empuje horizontal convergente guiado en máquina', 'https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?auto=format&fit=crop&w=400&q=80'),
                   ('Press Inclinado en Multipower', 'CHEST', 'Empuje inclinado guiado en barra Smith para pectoral superior', 'https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?auto=format&fit=crop&w=400&q=80'),
                   ('Sentadilla en Multipower', 'LEGS', 'Sentadilla guiada en máquina Smith con trayectoria estable', 'https://images.unsplash.com/photo-1574680096145-d05b474e2155?auto=format&fit=crop&w=400&q=80'),
                   ('Remo Gironda Agarre Ancho', 'BACK', 'Tracción horizontal en polea baja con barra ancha para espalda alta', 'https://images.unsplash.com/photo-1603287681836-b174ce5074c2?auto=format&fit=crop&w=400&q=80'),
                   ('Remo Gironda Unilateral', 'BACK', 'Tracción horizontal a una mano en polea baja con maneral', 'https://images.unsplash.com/photo-1603287681836-b174ce5074c2?auto=format&fit=crop&w=400&q=80'),
                   ('Jalón al Pecho Agarre Ancho', 'BACK', 'Tracción vertical en polea alta con agarre prono amplio', 'https://images.unsplash.com/photo-1603287681836-b174ce5074c2?auto=format&fit=crop&w=400&q=80'),
                   ('Jalón al Pecho Agarre Medio', 'BACK', 'Tracción vertical en polea alta con agarre neutro o prono medio', 'https://images.unsplash.com/photo-1603287681836-b174ce5074c2?auto=format&fit=crop&w=400&q=80')
              ) AS v(name, muscle_group, description, image_url)
WHERE NOT EXISTS (
    SELECT 1 FROM exercises e WHERE LOWER(e.name) = LOWER(v.name)
);