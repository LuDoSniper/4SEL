export HOST_UID := $(shell id -u)
export HOST_GID := $(shell id -g)

DC       = docker compose
DATA_DIR = .docker/mariadb
BROWSER ?= chrome

$(DATA_DIR):
	mkdir -p $(DATA_DIR)

build: $(DATA_DIR)
	$(DC) pull
	$(DC) build

up: $(DATA_DIR)
	$(DC) up -d --wait

start: build up db

down:
	$(DC) down

stop:
	$(DC) stop

restart: down up

ps:
	$(DC) ps

logs:
	$(DC) logs -f

db:
	$(DC) exec -T mariadb mariadb -uroot -proot --init-command="SET FOREIGN_KEY_CHECKS=0" db_momentjeux < db_moment-jeux.sql

reset:
	$(DC) down -v
	rm -rf $(DATA_DIR)
	$(MAKE) up

db-test:
	$(DC) exec -T mariadb mariadb -uroot -proot -e "DROP DATABASE IF EXISTS db_momentjeux_test; CREATE DATABASE db_momentjeux_test"
	$(DC) exec -T mariadb mariadb -uroot -proot --init-command="SET FOREIGN_KEY_CHECKS=0" db_momentjeux_test < db_moment-jeux.sql

grid-up: $(DATA_DIR)
	$(DC) -f grid.yaml up -d --wait

grid-down:
	$(DC) -f grid.yaml down

grid-test:
	time env HEADLESS=true \
		BROWSER=$(BROWSER) \
 		GRID_URL=http://localhost:4444 \
 		BASE_URL=http://host.docker.internal:8082 \
 		./mvnw test
