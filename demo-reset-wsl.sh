#!/usr/bin/env bash
set -euo pipefail

DB_USER="${DB_USERNAME:-root}"
DB_PASS="${DB_PASSWORD:-test}"

# Demarrer MySQL/MariaDB local s'il ne repond pas encore
if ! MYSQL_PWD="$DB_PASS" mysqladmin ping -h 127.0.0.1 -u"$DB_USER" --silent >/dev/null 2>&1; then
  echo "Demarrage de MySQL local..."
  sudo service mysql start >/dev/null 2>&1 || sudo service mariadb start >/dev/null 2>&1
  for _ in $(seq 1 15); do
    if MYSQL_PWD="$DB_PASS" mysqladmin ping -h 127.0.0.1 -u"$DB_USER" --silent >/dev/null 2>&1; then
      break
    fi
    sleep 1
  done
fi

# Reinitialiser la base pour repartir sur un seed propre au demarrage
MYSQL_PWD="$DB_PASS" mysql -h 127.0.0.1 -u"$DB_USER" -e \
  "DROP DATABASE IF EXISTS ensam_reservations; CREATE DATABASE ensam_reservations;"

BOOKED_DATE=$(date -d "+1 day" +%Y-%m-%d)

echo ""
echo "Base ensam_reservations reinitialisee (MySQL local)."
echo "Lancez maintenant l'application :"
echo "  ./mvnw spring-boot:run -Dmaven.compiler.release=17"
echo ""
echo "Infos pour la demo :"
echo "  Admin (fenetre normale)      : adam.achoubir@ensam.ma"
echo "  Enseignant (fenetre privee)  : enseignant@ensam.ma"
echo "  Creneau deja pris (Amphi A)  : $BOOKED_DATE de 09:00 a 11:00"
