import csv,sys,os,re
B='C:/5IIR/tps jee/etude-cas-apis-hotel/'
R=B+'bench/results/'
L=list(csv.DictReader(open(R+'latency.csv'))); T=list(csv.DictReader(open(R+'load.csv')))
P=['rest','soap','graphql','grpc']; N={'rest':'REST','soap':'SOAP','graphql':'GraphQL','grpc':'gRPC'}
t=sys.argv[1]
def row(*c,w=12): print(''.join(str(x).ljust(w) for x in c))
if t=='lat':
    print('Performances : temps de reponse moyen (ms), 60 cycles CRUD, 1 utilisateur')
    row('Taille','Operation',*[N[p] for p in P])
    for s in ('1','10','100'):
        for op,lab in (('create','Creer'),('get','Consulter'),('update','Modifier'),('delete','Supprimer')):
            v=[next(float(r['avg_ms']) for r in L if r['proto']==p and r['size_kb']==s and r['op']==op) for p in P]
            row(s+' KB',lab,*[f'{x:.1f}' for x in v])
        print()
if t in('thr','cpu','mem'):
    key={'thr':('ops_per_s','Debit (operations/s), cycle CRUD 1 KB, 10 s par palier'),'cpu':('cpu_pct','CPU moyen du processus serveur (% de la machine)'),'mem':('rss_mb','Memoire du processus serveur (MB, fin de palier)')}[t]
    print(key[1]); row('Concurrents',*[N[p] for p in P])
    for v in ('10','100','500','1000'):
        row(v,*[next(r[key[0]] for r in T if r['proto']==p and r['vus']==v) for p in P])
    if t=='thr':
        print(); print('Taux d erreur (%)'); row('Concurrents',*[N[p] for p in P])
        for v in ('10','100','500','1000'): row(v,*[next(r['err_pct'] for r in T if r['proto']==p and r['vus']==v) for p in P])
if t=='simple':
    print('Simplicite d implementation (mesure sur le code du depot)'); row('Critere',*[N[p] for p in P],w=26)
    def loc(files): 
        n=0
        for f in files:
            if os.path.exists(B+f): n+=sum(1 for l in open(B+f,encoding='utf-8',errors='ignore') if l.strip())
        return n
    files={'rest':['src/main/java/com/example/hotel/rest/ReservationRestController.java'],
           'soap':['src/main/java/com/example/hotel/soap/Messages.java','src/main/java/com/example/hotel/soap/SoapConfig.java','src/main/java/com/example/hotel/soap/ReservationEndpoint.java','src/main/resources/xsd/reservations.xsd'],
           'graphql':['src/main/java/com/example/hotel/graphql/ReservationGraphQlController.java','src/main/resources/graphql/schema.graphqls'],
           'grpc':['src/main/java/com/example/hotel/grpc/GrpcServerConfig.java','src/main/proto/reservation.proto']}
    row('Lignes de code (non vides)',*[loc(files[p]) for p in P],w=26)
    row('Fichiers',*[len(files[p]) for p in P],w=26)
    row('Contrat / schema',"- (implicite)",'XSD + WSDL','schema.graphqls','.proto',w=26)
    row('Transport','HTTP/1.1 JSON','HTTP XML (SOAP 1.1)','HTTP JSON (POST)','HTTP/2 Protobuf',w=26)
    row('Generation de code','non','JAXB (manuel ici)','non','protoc (stubs)',w=26)
    print(); print('Securite (documentation des technologies, non mesuree) :')
    row('Critere',*[N[p] for p in P],w=26)
    row('TLS/SSL','Oui','Oui','Oui','Oui',w=26)
    row('Authentification','JWT / OAuth2','WS-Security','JWT / OAuth2','TLS mutuel / JWT',w=26)
if t=='sum':
    print('Resume global (moyennes sur les mesures de ce depot)'); row('Critere',*[N[p] for p in P],w=26)
    lat={p:sum(float(r['avg_ms']) for r in L if r['proto']==p)/len([1 for r in L if r['proto']==p]) for p in P}
    thr={p:sum(float(r['ops_per_s']) for r in T if r['proto']==p)/4 for p in P}
    cpu={p:sum(float(r['cpu_pct']) for r in T if r['proto']==p)/4 for p in P}
    mem={p:sum(float(r['rss_mb']) for r in T if r['proto']==p)/4 for p in P}
    row('Latence moyenne (ms)',*[f'{lat[p]:.1f}' for p in P],w=26)
    row('Debit moyen (ops/s)',*[f'{thr[p]:.0f}' for p in P],w=26)
    row('CPU moyen (%)',*[f'{cpu[p]:.1f}' for p in P],w=26)
    row('Memoire moyenne (MB)',*[f'{mem[p]:.0f}' for p in P],w=26)
    best=lambda d,hi:N[(max if hi else min)(d,key=d.get)]
    print(); print('Meilleur : latence=%s  debit=%s  CPU=%s  memoire=%s'%(best(lat,0),best(thr,1),best(cpu,0),best(mem,0)))
