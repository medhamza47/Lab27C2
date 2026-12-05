    #!/usr/bin/env bash
    set -euo pipefail

    book_id=${1:-1}
    requests=${2:-50}
    [[ $book_id =~ ^[1-9][0-9]*$ && $requests =~ ^[1-9][0-9]*$ ]] || {
        echo "Usage : $0 ID NOMBRE_DE_REQUETES" >&2
        exit 2
    }

    ports=(8081 8083 8084)
    output=$(mktemp -d)
    for ((i = 0; i < requests; i++)); do
        (
            port=${ports[i % 3]}
            status=$(curl -sS --max-time 45 -o "$output/$i.json" -w '%{http_code}'                 -X POST "http://localhost:$port/api/books/$book_id/borrow") || status=000
            printf '%s %s
' "$status" "$port" > "$output/$i.status"
        ) &
    done
    wait

    awk '$1 == 200 {ok++; next} $1 == 409 {conflict++; next} {other++}
        END {printf "200 : %d
409 : %d
Autres : %d
", ok, conflict, other}' "$output"/*.status
    printf 'Détails : %s
' "$output"
