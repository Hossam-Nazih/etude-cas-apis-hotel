#!/bin/bash
# usage: run-all.sh   (jar déjà construit : mvn package)
DIR="$(cd "$(dirname "$0")" && pwd)"; ROOT="$DIR/.."; R="$DIR/results"; LOG="$DIR/logs"; mkdir -p "$R" "$LOG"; CORES=$(nproc)
[ -z "$ONLY_LOAD" ] && echo "proto,size_kb,op,avg_ms" > "$R/latency.csv"; echo "proto,vus,ops_per_s,err_pct,cpu_pct,rss_mb" > "$R/load.csv"
for p in rest soap graphql grpc; do
  port=8300; [ $p = grpc ] && port=50051
  (nohup java -Xms512m -Xmx512m -jar "$ROOT/target/hotel-api-1.0.0.jar" --spring.profiles.active=$p --server.tomcat.accept-count=1000 --server.tomcat.max-connections=10000 --server.tomcat.threads.max=200 > "$LOG/$p.log" 2>&1 &)
  for i in $(seq 60); do (echo > /dev/tcp/127.0.0.1/$port) >/dev/null 2>&1 && break; sleep 2; done; sleep 3
  cd "$DIR"
  k6 run -q --no-summary -e PROTO=$p -e MODE=load -e VUS=20 -e DUR=6s hotel.js >/dev/null 2>&1   # échauffement
  for s in ${SIZES:-1 10 100}; do
    k6 run -q --summary-export="$R/lat.json" -e PROTO=$p -e MODE=latency -e SIZE=$s hotel.js >/dev/null 2>&1
    python - "$p" "$s" "$R" <<'PY'
import sys,json
p,s,R=sys.argv[1:4]; m=json.load(open(R+'/lat.json'))['metrics']
for op in ('create','get','update','delete'): open(R+'/latency.csv','a').write(f"{p},{s},{op},{m['lat_'+op]['avg']:.2f}\n")
PY
  done
  for v in 10 100 500 1000; do
    s0=$(powershell -NoProfile -File snap.ps1 -Port $port); T0=$(date +%s.%N)
    k6 run -q --summary-export="$R/load.json" -e PROTO=$p -e MODE=load -e SIZE=1 -e VUS=$v -e DUR=10s hotel.js >/dev/null 2>&1
    T1=$(date +%s.%N); s1=$(powershell -NoProfile -File snap.ps1 -Port $port)
    python - "$p" "$v" "$R" "$s0" "$s1" "$T0" "$T1" "$CORES" <<'PY'
import sys,json
p,v,R,s0,s1,t0,t1,c=sys.argv[1:9]; m=json.load(open(R+'/load.json'))['metrics']
w=float(t1)-float(t0); ops=m['ops']['count']; er=m.get('errs',{}).get('count',0)
cpu=(float(s1.split(',')[0])-float(s0.split(',')[0]))/w/int(c)*100
open(R+'/load.csv','a').write(f"{p},{v},{ops/13.0:.1f},{er/max(ops,1)*100:.2f},{cpu:.1f},{s1.split(',')[1]}\n")
PY
    echo "done $p $v"
  done
  pid=$(netstat -ano | grep LISTENING | grep -E ":$port " | awk '{print $5}' | head -1); [ -n "$pid" ] && taskkill //PID $pid //F >/dev/null 2>&1
  sleep 3
done
echo ALLDONE
