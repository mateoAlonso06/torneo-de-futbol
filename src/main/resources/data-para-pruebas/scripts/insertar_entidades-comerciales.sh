# URL del endpoint
ENTIDAD_SINGULAR = "entidad-comercial"
ENTIDAD="entidades-comerciales"

URL="http://localhost:8080/api/v1/entidades-comerciales"

# Archivo JSON con los datos
FILE="../entidades-comerciales.json"

# Verificar que jq esté instalado
if ! command -v jq &> /dev/null; then
  echo "❌ Error: jq no está instalado. Ejecuta: sudo apt install jq"
  exit 1
fi

# Verificar que el archivo existe
if [ ! -f "$FILE" ]; then
  echo "❌ No se encontró el archivo $FILE"
  exit 1
fi

# Leer cantidad de elementos
TOTAL=$(jq length "$FILE")
echo "📦 Enviando $TOTAL $ENTIDAD a $URL ..."

# Recorrer y enviar uno a uno
for ((i=0; i<TOTAL; i++)); do
  DATA=$(jq -c ".[$i]" "$FILE")
  echo "➡️  Enviando $ENTIDAD_SINGULAR $((i+1))/$TOTAL: $DATA"
  curl -s -X POST "$URL" \
       -H "Content-Type: application/json" \
       -d "$DATA" | jq .
done

echo "✅ Todos lxs $ENTIDAD fueron enviados correctamente."