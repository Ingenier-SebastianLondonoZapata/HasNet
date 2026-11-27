INSERT INTO bdTarifas (concepto, descripcion, valor) VALUES
    ('MENSUALIDAD_SERVICIO_ESPECIAL', 'Mensualidad por cada módulo o acción especial', 10000),
    ('MENSUALIDAD_EMPRESA_ADICIONAL', 'Mensualidad por cada empresa adicional (multiempresa)', 10000),
    ('ACTIVACION_FACTURACION_ELECTRONICA', 'Activación de facturación electrónica (cobro único)', 0)
ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion);
