-- 1. Catálogo de ejercicios (globales si created_by IS NULL, o personalizados por usuario)
CREATE TABLE IF NOT EXISTS exercises (
                                         id BIGSERIAL PRIMARY KEY,
                                         name VARCHAR(100) NOT NULL,
    muscle_group VARCHAR(50) NOT NULL, -- 'CHEST', 'BACK', 'LEGS', 'SHOULDERS', 'ARMS', 'CORE', 'FULL_BODY'
    description TEXT,
    created_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                             CONSTRAINT fk_exercise_creator FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
    );

-- Índice opcional para evitar duplicados globales con el mismo nombre
CREATE UNIQUE INDEX IF NOT EXISTS idx_exercises_global_name ON exercises(LOWER(name)) WHERE created_by IS NULL;

-- 2. Rutinas de entrenamiento (creadas por el propio usuario o asignadas por su entrenador)
CREATE TABLE IF NOT EXISTS routines (
                                        id BIGSERIAL PRIMARY KEY,
                                        user_id BIGINT NOT NULL,       -- Dueño de la rutina (el atleta)
                                        created_by BIGINT NOT NULL,    -- Quién la creó (el propio atleta o su TRAINER)
                                        name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                             CONSTRAINT fk_routine_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_routine_creator FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE
    );

CREATE INDEX IF NOT EXISTS idx_routines_user ON routines(user_id);

-- 3. Ejercicios incluidos dentro de una rutina (con objetivos de series/reps)
CREATE TABLE IF NOT EXISTS routine_exercises (
                                                 id BIGSERIAL PRIMARY KEY,
                                                 routine_id BIGINT NOT NULL,
                                                 exercise_id BIGINT NOT NULL,
                                                 day_label VARCHAR(50),         -- Ej: 'Día 1 - Empuje', 'Lunes', 'Torso'
    order_index INT NOT NULL DEFAULT 1,
    target_sets INT NOT NULL DEFAULT 3,
    target_reps VARCHAR(30) NOT NULL DEFAULT '8-12',
    rest_seconds INT DEFAULT 90,
    notes TEXT,
    CONSTRAINT fk_re_routine FOREIGN KEY (routine_id) REFERENCES routines(id) ON DELETE CASCADE,
    CONSTRAINT fk_re_exercise FOREIGN KEY (exercise_id) REFERENCES exercises(id) ON DELETE RESTRICT
    );

-- 4. Registro histórico de marcas por serie (el progreso real en el gym)
CREATE TABLE IF NOT EXISTS exercise_logs (
                                             id BIGSERIAL PRIMARY KEY,
                                             user_id BIGINT NOT NULL,
                                             routine_exercise_id BIGINT,    -- Opcional: vincula la marca al ejercicio de la rutina
                                             exercise_id BIGINT NOT NULL,   -- Ejercicio realizado
                                             set_number INT NOT NULL DEFAULT 1,
                                             weight_kg NUMERIC(6, 2) NOT NULL,
    reps INT NOT NULL,
    rpe NUMERIC(3, 1),             -- Esfuerzo percibido (1 a 10), opcional
    notes VARCHAR(255),
    logged_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT fk_log_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_log_re FOREIGN KEY (routine_exercise_id) REFERENCES routine_exercises(id) ON DELETE SET NULL,
    CONSTRAINT fk_log_exercise FOREIGN KEY (exercise_id) REFERENCES exercises(id) ON DELETE CASCADE
    );

CREATE INDEX IF NOT EXISTS idx_logs_user_exercise ON exercise_logs(user_id, exercise_id, logged_at DESC);

-- 5. Comentarios / Feedback del entrenador sobre la rutina del asesorado
CREATE TABLE IF NOT EXISTS routine_comments (
                                                id BIGSERIAL PRIMARY KEY,
                                                routine_id BIGINT NOT NULL,
                                                author_id BIGINT NOT NULL,
                                                comment TEXT NOT NULL,
                                                created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                                CONSTRAINT fk_comment_routine FOREIGN KEY (routine_id) REFERENCES routines(id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_author FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
    );

-- Seed inicial: Catálogo base de ejercicios esenciales
INSERT INTO exercises (name, muscle_group, description) VALUES
-- PECHO (CHEST)
('Press de Banca con Barra', 'CHEST', 'Empuje horizontal tumbado en banco plano para pectoral general'),
('Press Inclinado con Mancuernas', 'CHEST', 'Empuje en banco inclinado a 30-45° enfocado en haz clavicular'),
('Press Inclinado con Barra', 'CHEST', 'Empuje compuesto en banco inclinado para fuerza en pectoral superior'),
('Fondos en Paralelas (Dips)', 'CHEST', 'Empuje vertical con torso ligeramente inclinado para pectoral inferior y tríceps'),
('Aperturas en Polea (Cruce de Poleas)', 'CHEST', 'Aducción horizontal con tensión constante en todo el recorrido'),
('Aperturas con Mancuernas en Banco Plano', 'CHEST', 'Aislamiento de pectoral en estiramiento sobre banco plano'),
('Press de Pecho en Máquina Convergente', 'CHEST', 'Empuje horizontal guiado ideal para hipertrofia segura'),

-- ESPALDA (BACK)
('Dominadas', 'BACK', 'Tracción vertical con peso corporal o lastre enfocada en dorsal ancho'),
('Jalón al Pecho en Polea Alta', 'BACK', 'Tracción vertical con agarre prono ancho para amplitud de espalda'),
('Remo con Barra', 'BACK', 'Tracción horizontal inclinado para densidad de espalda media y dorsal'),
('Remo en Polea Baja (Gironda)', 'BACK', 'Tracción horizontal sentado con agarre neutro cerrado'),
('Remo Unilateral con Mancuerna', 'BACK', 'Tracción unilateral apoyado en banco para corregir asimetrías'),
('Remo en Máquina T / Pecho Apoyado', 'BACK', 'Tracción horizontal sin fatiga lumbar para máxima carga en espalda alta'),
('Pull-Over en Polea Alta', 'BACK', 'Extensión de hombro con brazos semiextendidos para aislamiento del dorsal'),

-- PIERNAS (LEGS)
('Sentadilla Libre con Barra', 'LEGS', 'Sentadilla trasera profunda, ejercicio rey para cuádriceps y tren inferior'),
('Sentadilla Frontal con Barra', 'LEGS', 'Variante con barra sobre deltoides anterior para mayor énfasis en cuádriceps'),
('Prensa de Piernas 45°', 'LEGS', 'Empuje de tren inferior en máquina inclinada'),
('Peso Muerto Rumano', 'LEGS', 'Bisagra de cadera enfocada en isquiosurales y glúteo mayor'),
('Zancadas / Búlgaras con Mancuernas', 'LEGS', 'Empuje unilateral de pierna para cuádriceps, glúteo y estabilidad'),
('Extensiones de Cuádriceps en Máquina', 'LEGS', 'Aislamiento de cuádriceps mediante extensión de rodilla'),
('Curl Femoral Tumbado o Sentado', 'LEGS', 'Aislamiento de isquiosurales mediante flexión de rodilla'),
('Hip Thrust con Barra', 'LEGS', 'Extensión de cadera con espalda apoyada para máxima activación de glúteos'),
('Elevación de Talones de Pie (Gemelos)', 'LEGS', 'Flexión plantar con rodilla extendida enfocada en el gastrocnemio'),

-- HOMBROS (SHOULDERS)
('Press Militar con Barra', 'SHOULDERS', 'Empuje vertical estricto de pie para deltoides anterior y fuerza general'),
('Press de Hombros con Mancuernas Sentado', 'SHOULDERS', 'Empuje vertical sentado con mayor libertad articular'),
('Elevaciones Laterales con Mancuernas', 'SHOULDERS', 'Abducción de hombro para dar amplitud al deltoides lateral'),
('Elevaciones Laterales en Polea', 'SHOULDERS', 'Abducción de hombro con perfil de resistencia constante'),
('Pájaros con Mancuernas (Posterior)', 'SHOULDERS', 'Abducción horizontal inclinado para deltoides posterior'),
('Face Pull en Polea Alta', 'SHOULDERS', 'Tracción hacia el rostro con rotación externa para deltoides posterior y manguito rotador'),
('Remo al Mentón con Barra Z', 'SHOULDERS', 'Tracción vertical con agarre medio para deltoides lateral y trapecio'),

-- BRAZOS (ARMS - Bíceps y Tríceps)
('Curl de Bíceps con Barra Z', 'ARMS', 'Flexión de codo de pie con agarre semi-supino cómodo para muñecas'),
('Curl Alterno con Mancuernas', 'ARMS', 'Flexión de codo con supinación de antebrazo'),
('Curl Martillo con Mancuernas', 'ARMS', 'Flexión de codo con agarre neutro enfocada en braquial y braquiorradial'),
('Curl Predicador (Banco Scott)', 'ARMS', 'Flexión de codo con brazo apoyado para evitar impulso'),
('Extensiones de Tríceps en Polea con Cuerda', 'ARMS', 'Extensión de codo enfocada en cabeza lateral y medial del tríceps'),
('Press Francés con Barra Z', 'ARMS', 'Extensión de codo tumbado con énfasis en la cabeza larga del tríceps'),
('Press de Banca Agarre Cerrado', 'ARMS', 'Empuje compuesto pesado con alta demanda en los tríceps'),
('Extensión de Tríceps Tras Nuca en Polea o Mancuerna', 'ARMS', 'Extensión con hombro flexionado para máximo estiramiento de cabeza larga'),

-- ABDOMEN / CORE (CORE)
('Plancha Abdominal (Plank)', 'CORE', 'Estabilización isométrica anti-extensión del core'),
('Elevaciones de Piernas Colgado', 'CORE', 'Flexión de cadera y columna enfocada en recto abdominal inferior'),
('Crunch en Polea Alta', 'CORE', 'Flexión de tronco con resistencia progresiva para hipertrofia abdominal'),
('Rueda Abdominal (Ab Wheel)', 'CORE', 'Ejercicio avanzado de anti-extensión para todo el cinturón abdominal'),
('Press Pallof en Polea', 'CORE', 'Estabilización isométrica anti-rotación para oblicuos y transverso'),
('Russian Twist / Giros Rusos', 'CORE', 'Rotación de tronco controlada para oblicuos'),

-- CUERPO COMPLETO / POTENCIA (FULL_BODY)
('Peso Muerto Convencional', 'FULL_BODY', 'Levantamiento compuesto total de cadena posterior, espalda y agarre'),
('Cargada y Press (Clean & Press)', 'FULL_BODY', 'Levantamiento olímpico adaptado de potencia de cuerpo completo'),
('Thrusters con Barra o Mancuernas', 'FULL_BODY', 'Combinación explosiva de sentadilla frontal y press vertical'),
('Swing con Kettlebell', 'FULL_BODY', 'Bisagra de cadera explosiva para potencia de glúteos, isquios y acondicionamiento'),
('Paseo del Granjero (Farmer Walk)', 'FULL_BODY', 'Caminata con carga pesada para agarre, trapecios, core y estabilidad'),
('Burpees', 'FULL_BODY', 'Ejercicio metabólico de cuerpo completo con peso corporal'),
('Plancha Abdominal', 'CORE', 'Estabilización isométrica del core');