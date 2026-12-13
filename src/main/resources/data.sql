INSERT INTO categories (name, description) VALUES ('ENTRADAS', 'Platos para iniciar la comida') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, description) VALUES ('PLATOS_FUERTES', 'Platos principales') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, description) VALUES ('POSTRES', 'Platos dulces para cerrar la comida') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, description) VALUES ('BEBIDAS', 'Bebidas frías y calientes') ON CONFLICT (name) DO NOTHING;
INSERT INTO categories (name, description) VALUES ('ACOMPANAMIENTOS', 'Porciones adicionales') ON CONFLICT (name) DO NOTHING;