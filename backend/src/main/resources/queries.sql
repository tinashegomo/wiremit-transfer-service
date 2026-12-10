/*Query A: Pending transfers older than one hour*/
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


/*Query B: Total amount and fees per customer for this month*/
SELECT
    c.id AS customer_id,

    c.first_name || ' ' || c.last_name AS customer_name,

    COALESCE(SUM(t.amount), 0) AS total_amount,

    COALESCE(SUM(t.fee), 0) AS total_fees

FROM customers c

LEFT JOIN transfers t
    ON c.id = t.customer_id

   AND t.created_at >= DATE_TRUNC('month', CURRENT_TIMESTAMP)

   AND t.created_at < DATE_TRUNC('month', CURRENT_TIMESTAMP)
                          + INTERVAL '1 month'

GROUP BY
    c.id,
    c.first_name,
    c.last_name

ORDER BY total_amount DESC;


/*Query C: Customers who have never sent a transfer*/
SELECT
    c.id,
    c.first_name,
    c.last_name,
    c.email

FROM customers c

WHERE NOT EXISTS (

    SELECT 1

    FROM transfers t

    WHERE t.customer_id = c.id

);



