import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';

// Custom metrics to monitor application responsiveness
const errorRate = new Rate('errors');
const courseFetchDuration = new Trend('course_fetch_duration');

const BASE_URL = __ENV.BASE_URL || 'http://host.docker.internal:8080';

export const options = {
  stages: [
    { duration: '10s', target: 50 },   // Warm-up to 50 concurrent virtual users
    { duration: '20s', target: 200 },  // Ramp-up to 200 users
    { duration: '20s', target: 500 },  // Stress peak: 500 concurrent users
    { duration: '10s', target: 0 },    // Ramp-down
  ],
  thresholds: {
    // We expect error rate to stay below 1% under normal conditions
    errors: ['rate<0.01'],
    // 95% of requests should complete within 300ms
    http_req_duration: ['p(95)<300'],
  },
};

// Setup stage: authenticate once and share JWT with all VUs
export function setup() {
  const loginUrl = `${BASE_URL}/api/auth/login`;
  const payload = JSON.stringify({
    email: 'dane@gmail.com',
    password: 'password123',
  });

  const params = {
    headers: {
      'Content-Type': 'application/json',
    },
  };

  const res = http.post(loginUrl, payload, params);

  const loginSuccess = check(res, {
    'login status 200': (r) => r.status === 200,
    'has token': (r) => r.json('token') !== undefined,
  });

  if (!loginSuccess) {
    throw new Error(`Failed to authenticate setup user. Status: ${res.status}, body: ${res.body}`);
  }

  const token = res.json('token');
  return { token };
}

export default function (data) {
  const params = {
    headers: {
      'Authorization': `Bearer ${data.token}`,
      'Content-Type': 'application/json',
    },
  };

  const res = http.get(`${BASE_URL}/api/courses/1`, params);

  const success = check(res, {
    'status is 200': (r) => r.status === 200,
    'valid course returned': (r) => {
      try {
        return r.json('courseId') === 1;
      } catch (e) {
        return false;
      }
    },
  });

  errorRate.add(!success);
  courseFetchDuration.add(res.timings.duration);

  // Small pacing between iterations (5ms) to simulate realistic rapid calls without pure hammering
  sleep(0.005);
}
