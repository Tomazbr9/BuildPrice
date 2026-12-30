-- Somente para um banco local de desenvolvimento. Valores fictícios, sem validade comercial.
DO $$
DECLARE
    version_id CONSTANT uuid := 'badd0000-0000-4000-8000-000000000001';
    composition_id_demo CONSTANT uuid := 'badd0000-0000-4000-8000-000000000002';
    item_id_demo CONSTANT uuid := 'badd0000-0000-4000-8000-000000000003';
    sp_id uuid;
BEGIN
    SELECT id INTO STRICT sp_id FROM tb_states WHERE state_abbreviation = 'SP';
    IF EXISTS (SELECT 1 FROM tb_sinapi_table_versions WHERE id <> version_id) THEN
        RAISE EXCEPTION 'Catálogo já preenchido. Use um banco local vazio para a demonstração.';
    END IF;

    INSERT INTO tb_sinapi_table_versions (id, state_id, reference_month, tax_relief_regime, publication_date)
    VALUES (version_id, sp_id, DATE '2000-01-01', 'NOT_EXEMPTED', DATE '2000-02-01')
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO tb_items (id, version_table_id, code, description, unit, unit_price)
    VALUES (item_id_demo, version_id, '900001', 'Tinta de demonstração', 'L', 20.00)
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO tb_compositions (id, version_table_id, code, description, unit, unit_cost)
    VALUES (composition_id_demo, version_id, '900002', 'Pintura de demonstração', 'M2', 10.00)
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO tb_composition_items (id, composition_id, item_id, coefficient)
    VALUES ('badd0000-0000-4000-8000-000000000004', composition_id_demo, item_id_demo, 0.5)
    ON CONFLICT (id) DO NOTHING;
END $$;
