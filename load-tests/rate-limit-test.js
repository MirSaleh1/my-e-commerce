import http from 'k6/http';
import { check } from 'k6';

export const options = {
  vus: 5,          // 5 virtual istifadəçi eyni anda sorğu atır
  duration: '5s',  // 5 saniyə boyunca dayanmadan davam edir
};

export default function () {
  const res = http.get('http://localhost:8080/api/products');
  check(res, {
    'status is 200 OK': (r) => r.status === 200,
    'rate limited (429)': (r) => r.status === 429,
  });
}
