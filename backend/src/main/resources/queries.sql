
SELECT
    t.id AS transfer_id,
    c.first_name || ' ' || c.last_name AS customer_name,
    r.first_name || ' ' || r.last_name AS recipient_name,
    t.amount,
    t.fee,
    t.total,
    t.status,
    t.created_at

FROM transfers t

JOIN customers c
    ON t.customer_id = c.id

JOIN recipients r
    ON t.recipient_id = r.id
   AND t.customer_id = r.customer_id

WHERE t.status = 'PENDING'

AND t.created_at < CURRENT_TIMESTAMP - INTERVAL '1 hour'

ORDER BY t.created_at ASC;
