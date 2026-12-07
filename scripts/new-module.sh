#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
BASE_PACKAGE_PATH="src/main/java/com/herramientas/v1"
TEST_PACKAGE_PATH="src/test/java/com/herramientas/v1"

WITH_GITKEEP=false
WITH_TESTS=false
MODULE_NAME=""

usage() {
    cat <<EOF
Uso: $(basename "$0") <nombre_modulo> [opciones]

Crea la estructura de carpetas de arquitectura hexagonal para un nuevo modulo.

Opciones:
  --gitkeep    Crea un archivo .gitkeep en cada carpeta vacia (para versionar en Git)
  --tests      Crea tambien la estructura espejo en src/test/java
  -h, --help   Muestra esta ayuda

Ejemplos:
  ./scripts/new-module.sh derivadas
  ./scripts/new-module.sh matrices --gitkeep --tests
EOF
}

while [[ $# -gt 0 ]]; do
    case "$1" in
        --gitkeep)
            WITH_GITKEEP=true
            shift
            ;;
        --tests)
            WITH_TESTS=true
            shift
            ;;
        -h|--help)
            usage
            exit 0
            ;;
        -*)
            echo "Error: opcion desconocida '$1'" >&2
            usage >&2
            exit 1
            ;;
        *)
            if [[ -n "$MODULE_NAME" ]]; then
                echo "Error: solo se espera un nombre de modulo (recibido extra: '$1')" >&2
                usage >&2
                exit 1
            fi
            MODULE_NAME="$1"
            shift
            ;;
    esac
done

if [[ -z "$MODULE_NAME" ]]; then
    echo "Error: debes indicar el nombre del modulo." >&2
    usage >&2
    exit 1
fi

if [[ ! "$MODULE_NAME" =~ ^[a-zA-Z_][a-zA-Z0-9_]*$ ]]; then
    echo "Error: '$MODULE_NAME' no es un nombre de paquete Java valido (usa solo letras, numeros o '_')." >&2
    exit 1
fi

TARGET_DIR="${PROJECT_ROOT}/${BASE_PACKAGE_PATH}/${MODULE_NAME}"

if [[ -d "$TARGET_DIR" ]]; then
    echo "Aviso: el modulo '${MODULE_NAME}' ya existe en ${TARGET_DIR}. Se crearan solo las carpetas faltantes."
fi

DIRS=(
    "domain/model"
    "domain/exception"
    "application/port/in"
    "application/port/out"
    "application/service"
    "infra/adapter/in/web/dto"
    "infra/adapter/in/web/mapper"
    "infra/adapter/out/persistence/jpa/entity"
    "infra/adapter/out/persistence/jpa/mapper"
    "infra/adapter/out/persistence/jpa/repository"
)

for dir in "${DIRS[@]}"; do
    full_path="${TARGET_DIR}/${dir}"
    mkdir -p "$full_path"
    if [[ "$WITH_GITKEEP" == true ]] && [[ -z "$(ls -A "$full_path")" ]]; then
        touch "${full_path}/.gitkeep"
    fi
done

if [[ "$WITH_TESTS" == true ]]; then
    TEST_DIR="${PROJECT_ROOT}/${TEST_PACKAGE_PATH}/${MODULE_NAME}"
    TEST_DIRS=(
        "domain"
        "application/service"
        "infra/adapter/in/web"
        "infra/adapter/out/persistence"
    )
    for dir in "${TEST_DIRS[@]}"; do
        full_path="${TEST_DIR}/${dir}"
        mkdir -p "$full_path"
        if [[ "$WITH_GITKEEP" == true ]] && [[ -z "$(ls -A "$full_path")" ]]; then
            touch "${full_path}/.gitkeep"
        fi
    done
fi

echo "Estructura hexagonal lista en: ${TARGET_DIR}"
cat <<EOF
${MODULE_NAME}/
├── domain/
│   ├── model/
│   └── exception/
├── application/
│   ├── port/
│   │   ├── in/
│   │   └── out/
│   └── service/
└── infra/
    └── adapter/
        ├── in/
        │   └── web/
        │       ├── dto/
        │       └── mapper/
        └── out/
            └── persistence/
                └── jpa/
                    ├── entity/
                    ├── mapper/
                    └── repository/
EOF

if [[ "$WITH_TESTS" == true ]]; then
    echo ""
    echo "Carpetas de tests creadas en: ${PROJECT_ROOT}/${TEST_PACKAGE_PATH}/${MODULE_NAME}"
fi
