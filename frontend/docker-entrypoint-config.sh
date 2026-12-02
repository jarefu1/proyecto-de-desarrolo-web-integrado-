#!/bin/sh
set -eu
: "${MHM_API_BASE:?Configura MHM_API_BASE con la URL HTTPS de la API terminada en /api/v1}"
envsubst '${MHM_API_BASE}' < /opt/config.js.template > /usr/share/nginx/html/config.js
