import http from 'k6/http';
import grpc from 'k6/net/grpc';
import { Trend, Counter } from 'k6/metrics';

// PROTO = rest | soap | graphql | grpc ; MODE = latency | load ; SIZE = 1 | 10 | 100 (Ko) ; VUS ; DUR
const P = __ENV.PROTO, MODE = __ENV.MODE || 'load', SIZE = parseInt(__ENV.SIZE || '1');
const HTTP = 'http://localhost:8300', NS = 'http://hotel.example.com/reservations';
const lat = { create: new Trend('lat_create', true), get: new Trend('lat_get', true), update: new Trend('lat_update', true), delete: new Trend('lat_delete', true) };
const ops = new Counter('ops'), errs = new Counter('errs');

export const options = MODE === 'latency'
  ? { vus: 1, iterations: 60, summaryTrendStats: ['avg', 'med', 'p(95)'] }
  : { stages: [{ duration: '3s', target: parseInt(__ENV.VUS || '10') }, { duration: __ENV.DUR || '10s', target: parseInt(__ENV.VUS || '10') }], summaryTrendStats: ['avg', 'med', 'p(95)'] };

const prefs = 'p'.repeat(SIZE * 1000);
const J = { headers: { 'Content-Type': 'application/json' } };
const X = { headers: { 'Content-Type': 'text/xml; charset=utf-8' } };
const now = () => (typeof performance !== 'undefined' ? performance.now() : Date.now());
const resBody = (id) => `<tns:reservation xmlns:tns="${NS}"><tns:id>${id || 0}</tns:id><tns:clientId>1</tns:clientId><tns:chambreId>1</tns:chambreId><tns:dateDebut>2027-01-10</tns:dateDebut><tns:dateFin>2027-01-13</tns:dateFin><tns:preferences>${prefs}</tns:preferences></tns:reservation>`;
const env = (inner) => `<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"><soapenv:Body>${inner}</soapenv:Body></soapenv:Envelope>`;
const body = () => ({ clientId: 1, chambreId: 1, dateDebut: '2027-01-10', dateFin: '2027-01-13', preferences: prefs });

const client = new grpc.Client();
client.load([], 'reservation.proto');   // load() must run in the k6 init context
let connected = false;
function ensureGrpc() {
  if (!connected) { client.connect('localhost:50051', { plaintext: true }); connected = true; }
}

function timed(name, fn) {
  const t = now(); const ok = fn(); lat[name].add(now() - t); ops.add(1); if (!ok) errs.add(1);
}

export default function () {
  let id = 0;
  if (P === 'rest') {
    timed('create', () => { const r = http.post(`${HTTP}/api/reservations`, JSON.stringify(body()), J); id = r.status === 201 ? r.json('id') : 0; return r.status === 201; });
    timed('get', () => http.get(`${HTTP}/api/reservations/${id}`).status === 200);
    timed('update', () => http.put(`${HTTP}/api/reservations/${id}`, JSON.stringify(body()), J).status === 200);
    timed('delete', () => http.del(`${HTTP}/api/reservations/${id}`).status === 204);
  } else if (P === 'soap') {
    const call = (inner, tag) => http.post(`${HTTP}/ws`, env(inner), X);
    timed('create', () => { const r = call(`<tns:createReservationRequest xmlns:tns="${NS}">${resBody(0)}</tns:createReservationRequest>`); const m = /<(?:\w+:)?id>(\d+)</.exec(r.body || ''); id = m ? m[1] : 0; return r.status === 200 && id; });
    timed('get', () => call(`<tns:getReservationRequest xmlns:tns="${NS}"><tns:id>${id}</tns:id></tns:getReservationRequest>`).status === 200);
    timed('update', () => call(`<tns:updateReservationRequest xmlns:tns="${NS}"><tns:id>${id}</tns:id>${resBody(id)}</tns:updateReservationRequest>`).status === 200);
    timed('delete', () => call(`<tns:deleteReservationRequest xmlns:tns="${NS}"><tns:id>${id}</tns:id></tns:deleteReservationRequest>`).status === 200);
  } else if (P === 'graphql') {
    const gql = (query, variables) => http.post(`${HTTP}/graphql`, JSON.stringify({ query, variables }), J);
    timed('create', () => { const r = gql('mutation($i: ReservationInput!){ createReservation(input:$i){ id } }', { i: body() }); try { id = r.json('data.createReservation.id'); } catch (e) { id = 0; } return r.status === 200 && id; });
    timed('get', () => { const r = gql('query($id: ID!){ reservation(id:$id){ id clientId chambreId dateDebut dateFin preferences } }', { id }); return r.status === 200 && !r.body.includes('"errors"'); });
    timed('update', () => { const r = gql('mutation($id: ID!, $i: ReservationInput!){ updateReservation(id:$id, input:$i){ id } }', { id, i: body() }); return r.status === 200 && !r.body.includes('"errors"'); });
    timed('delete', () => { const r = gql('mutation($id: ID!){ deleteReservation(id:$id) }', { id }); return r.status === 200 && !r.body.includes('"errors"'); });
  } else {
    ensureGrpc();
    const msg = () => ({ clientId: 1, chambreId: 1, dateDebut: '2027-01-10', dateFin: '2027-01-13', preferences: prefs });
    timed('create', () => { const r = client.invoke('hotel.ReservationService/Create', msg()); id = r.message ? r.message.id : 0; return r.status === grpc.StatusOK; });
    timed('get', () => client.invoke('hotel.ReservationService/Get', { id }).status === grpc.StatusOK);
    timed('update', () => client.invoke('hotel.ReservationService/Update', { ...msg(), id }).status === grpc.StatusOK);
    timed('delete', () => client.invoke('hotel.ReservationService/Delete', { id }).status === grpc.StatusOK);
  }
}
