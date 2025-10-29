cd ..
cd config
cd conf
cat còn
cat conf
ls
cd certbot/
ls
cd conf
ls
cd ..
cd config
ls
cd live/
ls
cd ..
ls
cd ..
ls
cd www/
ls
cd ..
ls
cd conf
ls
cd ..
cd config
ls
cd live/
ls
docker run -it --rm   -v "./certbot/config:/etc/letsencrypt"   -v "./certbot/www:/var/www/certbot"   certbot/certbot certonly   --webroot -w /var/www/certbot   --email quyenorj@gmail.com   --agree-tos   --no-eff-email    -d crm.brisky.online
cd ..
cd ..
cd ..
nano nginx/nginx.conf
cd certbot/config/
ls
cd live/
rm *
rm -rf *
cd ..
cd ..
cd ..
docker run -it --rm   -v "./certbot/config:/etc/letsencrypt"   -v "./certbot/www:/var/www/certbot"   certbot/certbot certonly   --webroot -w /var/www/certbot   --email quyenorj@gmail.com   --agree-tos   --no-eff-email    -d crm.brisky.online -d crm-api.brisky.online
docker run -it --rm   -v "./certbot/config:/etc/letsencrypt"   -v "./certbot/www:/var/www/certbot"   certbot/certbot certonly   --webroot -w /var/www/certbot   --email quyenorj@gmail.com   --agree-tos   --no-eff-email     -d crm-api.brisky.online
ls
ls certbot/config/live/
cd certbot/config/live/
ls
mv crm-api.brisky.online-0001/ crm-api.brisky.online
ls
cd ..
cd ..
cd ..
ls
cd certbot/
ls -lat
ls conf
ls config
ls www
cd ..
nano docker-compose.yml 
cd nginx/
cat nginx.conf.bk 
rm nginx.conf nginx.conf.bk
nano nginx.conf
cd ..
docker compose up -d --build
docker ps
docker ps -a
docker logs 62f8ea8b76a0
nano docker-compose
nano docker-compose.yml 
nano docker-compose.yml 
docker compose down 
docker compose up -d --build
docker ps
docker ps -a
docker logs 3d8c3c1c719b
ls ./certbot/config/live/crm.brisky.online/
nano docker-compose.yml 
ls
ls ./certbot/config/live/crm.brisky.online/
ls ./certbot/config/live/crm-api.brisky.online/
cd ngĩn
ls
cd nginx
ls
nano nginx.conf
cd ..
docker compose up -d --build
docker ps
docker ps -a
docker logs 3d8c3c1c719b
nano /nginx/nginx.conf
nano ./nginx/nginx.conf
docker compose up -d --build
docker ps
nano .env
nano docker-compose.yml 
psql
sudo apt update
sudo apt install postgresql-client
psql
psql -h omnibox-prod-rds-postgres-01.ct5zjdekp2c7.ap-southeast-1.rds.amazonaws.com -u postgres -dpostgres
psql -h omnibox-prod-rds-postgres-01.ct5zjdekp2c7.ap-southeast-1.rds.amazonaws.com -U postgres -dpostgres
pg_dump
pg_dump -h omnibox-prod-rds-postgres-01.ct5zjdekp2c7.ap-southeast-1.rds.amazonaws.com -U postgres -dbrkprod -f brisky.sql
ls
docker compose up -d --build
docker ps
cat .env
psql -h localhost -Upostgres -d db_test
psql -h localhost -Uadmin -d db_test
psql -h localhost -Uadmin -d brkprod < brisky.sql
nano docker-compose.yml 
nano .env
nano docker-compose.yml 
docker compose up -d --build
docker ps
docker ps -a
docker logs 5a460c1195f8
nano docker-compose.yml 
docker compose up -d --build
nano docker-compose.yml 
docker compose up -d --build
docker ps
docker ps
psql -h localhost -Uadmin -d db_test
nano docker-compose.yml 
docker compose up -d --build
docker ps
docker ps -a
docker ps -a
ls -la
docker ps -a
exit
docker ps -a
docker start brisky-api root-nginx-1 root-certbot-1 brisky-web
docker ps -a
docker ps -a
docker logs -f brisky-api
docker logs -n 500 brisky-api
docker logs -n 500 brisky-api
docker logs -h
docker logs --help
docker ps -a
docker logs -f root-nginx-1
docker logs --tail 1000 root-nginx-1
docker logs --tail 1000 brisky-api
docker ps -a
ls -la
cat docker-compose.yml 
docker logs --tail 1000 root-db-1
docker ps -a
docker logs --tail 1000 root-db-1
cat docker-compose.yml 
ls -la /var/lib/
echo ${POSTGRES_USER}
echo ${POSTGRES_PASSWORD}
echo $(POSTGRES_PASSWORD)
ls -la
cat .psql_history 
docker ps- a
docker ps -a
clear
cat docker-compose.yml 
ls -la
ls -la /var/lib/polkit-1/
docker logs --tail 1000 root-db-1
ls -la
cd /var/backups/
ls -a
cd /var/lib/
ls -la
docker ps- a
docker ps -a
docker images
grep data_directory /etc/postgresql/14/main/postgresql.conf
docker exec -it root-db-1 sh
docker exec -it root-db-1 sh
docker ps -a
docker ls -a
docker context ls
cd ~/
cat docker-compose.yml 
cat docker-compose.yml 
docker ps -a
dpkg -l | grep postgresql
docker logs --tail 100 root-db-1
docker volume inspect db_data
docker volume
docker volume ls
docker volume inspect root_db_data
cd /var/lib/docker/volumes/root_db_data
cd ../
ls -la
sudo chmod 777 *
ls -la
cd root_db_data/
ls -la
sudo chmod 777 *
ls -la
cd _data/
ls -la
sudo chmod 777 *
ls -la
docker logs --tail 50 root-db-1
docker logs --tail 50 root-db-1
docker logs --tail 50 root-db-1
docker logs --tail 50 root-db-1
docker logs --tail 50 root-db-1
docker logs --tail 50 root-db-1
docker logs -f root-db-1
docker logs --tail 50 root-db-1
cd pg_tblspc/
ls -la
sudo chmod 777 *
ls -la
ls -a
ls -la
sudo chown 999:999 cpu_hu/PG_14_202107181
sudo chown 999:999 cpu_hu
sudo mkdir cpu_hu/PG_14_202107181
cd cpu_hu
ls -la
docker logs --tail 50 root-db-1
ls -la
sudo mv cpu_hu cpu_hu_backup
sudo mkdir cpu_hu/PG_14_202107181
sudo mkdir cpu_hu
sudo mkdir cpu_hu/PG_14_202107181
sudo chown 999:999 cpu_hu/PG_14_202107181
ls -la
sudo chown 999:999 cpu_hu
ls -la
docker logs --tail 100
docker logs --tail 100 root-db-1
docker logs --tail 100 root-db-1
docker logs --tail 100 root-db-1
ls -la
cd cpu_hu/
ls -la
cd PG_14_202107181/
ls -la
docker logs --tail 100 root-db-1
sudo mkdir pgsql_tmp
sudo chown 999:999 *
ls -la
cd ../
docker logs --tal 100 root-db-1
docker logs --tail 100 root-db-1
docker logs --tail 100 root-db-1
ls -la
cd ../
ls -a
cd ../
mv pg_tblspc/cpu_hu_backup ../
cd ../
ls -la
docker logs --tail 100 root-db-1
docker logs --tail 100 root-db-1
docker logs --tail 100 root-db-1
docker logs --tail 100 root-db-1
docker logs --tail 100 root-db-1
docker ps -a
docker start brisky-api root-nginx-1
docker logs --tail 100 brisky-api
docker logs --tail 100 brisky-api
docker logs --tail 100 brisky-api
docker logs --tail 100 brisky-api
docker logs --tail 100 brisky-api
docker logs --tail 100 brisky-api
docker logs --tail 100 brisky-api
docker logs --tail 100 brisky-api
docker ps -a
docker logs --tail 200 brisky-api
docker logs --tail 200 brisky-api
docker logs --tail 200 brisky-api
docker ps -a
docker logs --tail 100 root-nginx-1 
docker ps -
docker ps -a
docker logs --tail 200 brisky-api
docker logs --tail 200 brisky-api
docker logs --tail 200 brisky-api
cd ~
clear
ls -a
cat Dockerfile-FE 
docker ps -a
exit
ls -la
cd brisky-management-web
ls -la
rm -rf *
ls -la
cd ../
docker ps -a
cat Dockerfile-FE 
docker images
npm -v
docker stop brisky-web
docker rmi 6f92fe3bafc7
docker rmi 6f92fe3bafc7 --force
docker-compose -f docker-compose.yml 
docker compose -f docker-compose.yml run
docker compose up
docker ps -a
docker start root-db-1 brisky-api root-nginx-1 root-certbot-1 brisky-web
docker ps -a
docker ps -a
docker ps -a
docker ps -a
docker start root-nginx-1
docker ps -a
docker ps -a
docker ps -a
docker ps -a
docker ps -a
docker ps -a
docker ps -a
docker ps -a
clear
exit
docker ps -a
cat Dockerfile-BE 
curl localhost:8080/actuator
curl localhost:8080/brk-mgmt/service/actuator
curl localhost:8080/brk-mgmt/service/actuator/health
exit
ls -la
docker ps
cd conf
cd certbot/conf
ls -la
cat renewal
cd renewal
ls -la
cd ../.././
cd ../
certbot certificates
docker logs -f root-certbot-1
docker logs --tail 100 root-certbot-1
ls -la
cat docker-compose.yml 
docker exec -it root-certbot-1 sh
cat docker-compose.yml 
ls -la certbot/www/
ls -la certbot/conf
ls -la certbot/config
ls -la certbot/config/accounts/
docker logs --tail 100 root-certbot-1
ls -la certbot/config/live/
cat certbot/config/live/README 
ls -la
cat docker-compose.yml 
docker logs --tail 50 nginx
docker ps
docker logs --tail 50 root-nginx-1
docker ps
docker logs --tail 50 root-certbot-1
docker exec -it root-certbot-1 sh
docker exec -it root-nginx-1 sh
docker ps
docker logs --tail 50 root-nginx-1
cat docker-compose.yml 
cat nginx/nginx.conf 
docker ps
docker restart root-nginx-1
docker logs -f root-nginx-1
docker logs --tail 100 root-nginx-1
docker exec -it root-certbot-1
certbot renew sj
docker exec -it root-certbot-1 sh
ls -la
ls -la certbot/config/archive/
ls -la certbot/config/live/
cat docker-compose.yml 
ls -la certbot/config/
ls -la certbot/config/live/
ls -la certbot/config/archive/
docker exec -it root-certbot-1 sh
cat nginx/nginx.conf 
vi nginx/nginx.conf 
vi certbot/config/live/README 
cd certbot/www/
ls -la
cd ../
ls -la
cd conf
ls -la
cd ../config/
ls -la
ls -la archive/
cd ../../
cat docker-compose.yml 
docker logs --tail 100 root-cerbot-1
docker ps-
docker ps
docker logs --tail 100 root-certbot-1
ls -la /usr/local/lsws
exit
exit
ls
clear
ls
cat nginx.conf 
clear
ls
clear
ls
brisky-management-server/
CD brisky-management-server/
cd brisky-management-server/
ls
clear
ls
cd brk-mgmt-service/
;s
ls
cd src/
ls
cd main/
ls
cd java/
ls
cd brk/
ls
cd mgmt/
ls
cd service/q
ls
cd service/
ls
cd services/
ls
cat TeacherService.java 
exit
ls
docker ps
cat docker-compose.yml 
clear
ls
cd brisky-management-web
ls
cd src/
ls
clear
ls
ls -l
docker ps
cd brisky-management-web
ls -l
cd src
ls -l
nano app.jsx
ls -l
cd ../
cd ../
ls -l
du -sh
git statú
git status
cd brisky-management-server/
git status
git branch -a
cd ../
brisky-management-web
cd brisky-management-web
ls -l
git branch -a
git branch
cd ../
ls -l
ls -l
cd ../
ls -l
cd root
ls -l
du -sh
cd ../
ls -l
sudo ls /var/lib/docker/volumes/db_data/_data
sudo cd /var/lib/docker/volumes/db_data/_data
sudo ls -l /var/lib/docker/volumes/db_data/_data
sudo ls -l /var/lib/docker/volumes/db_data
sudo ls -l /var/lib/docker/volumes
ls -l
ls -l
cd root
ls -l
docker exec -t $(docker-compose ps -q db) pg_dump -U admin db_test > backup.sql
docker exec -t $(docker-compose ps -q db) pg_dump -U admin db_test > backup.sql
docker -ps
docker -ps
docker ps
docker exec -t root-db-1 pg_dump -U admin db_test > backup.sql
ls -l
git status
