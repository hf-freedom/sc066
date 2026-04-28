import axios from 'axios';

const API_BASE = '';

const api = axios.create({
  baseURL: API_BASE,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.response.use(
  (response) => {
    if (response.data && response.data.code === 200) {
      return response.data;
    }
    return Promise.reject(new Error(response.data?.message || '请求失败'));
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Landlord API
export const landlordApi = {
  getAll: () => api.get('/api/landlords'),
  getById: (id) => api.get(`/api/landlords/${id}`),
  create: (data) => api.post('/api/landlords', data),
  update: (id, data) => api.put(`/api/landlords/${id}`, data),
  delete: (id) => api.delete(`/api/landlords/${id}`),
};

// House API
export const houseApi = {
  getAll: () => api.get('/api/houses'),
  getById: (id) => api.get(`/api/houses/${id}`),
  getByLandlord: (landlordId) => api.get(`/api/houses/landlord/${landlordId}`),
  getAvailable: (checkIn, checkOut) => 
    api.get('/api/houses/available', { params: { checkInDate: checkIn, checkOutDate: checkOut } }),
  getSuspended: () => api.get('/api/houses/suspended'),
  getCleaning: () => api.get('/api/houses/cleaning'),
  create: (data) => api.post('/api/houses', data),
  update: (id, data) => api.put(`/api/houses/${id}`, data),
  delete: (id) => api.delete(`/api/houses/${id}`),
};

// Booking API
export const bookingApi = {
  getAll: () => api.get('/api/bookings'),
  getById: (id) => api.get(`/api/bookings/${id}`),
  getByHouse: (houseId) => api.get(`/api/bookings/house/${houseId}`),
  getByStatus: (status) => api.get(`/api/bookings/status/${status}`),
  create: (data) => api.post('/api/bookings', data),
  checkIn: (id) => api.post(`/api/bookings/${id}/checkin`),
  checkOut: (id) => api.post(`/api/bookings/${id}/checkout`),
  cancel: (id) => api.post(`/api/bookings/${id}/cancel`),
  refund: (id, amount) => api.post(`/api/bookings/${id}/refund?refundAmount=${amount}`),
  generateCheckInCode: (id) => api.post(`/api/bookings/${id}/generate-checkin-code`),
  getCheckInCodeByBooking: (id) => api.get(`/api/bookings/checkin-codes/booking/${id}`),
  validateCheckInCode: (code, houseId) => 
    api.post(`/api/bookings/validate-checkin-code?code=${code}&houseId=${houseId}`),
  refundDeposit: (id, deductedAmount) => 
    api.post(`/api/bookings/${id}/refund-deposit?deductedAmount=${deductedAmount || 0}`),
  getBookingDepositDeductions: (id) => 
    api.get(`/api/bookings/${id}/deposit-deductions`),
};

// Cleaning Task API
export const cleaningTaskApi = {
  getAll: () => api.get('/api/cleaning-tasks'),
  getById: (id) => api.get(`/api/cleaning-tasks/${id}`),
  getByHouse: (houseId) => api.get(`/api/cleaning-tasks/house/${houseId}`),
  getByStatus: (status) => api.get(`/api/cleaning-tasks/status/${status}`),
  getPending: () => api.get('/api/cleaning-tasks/pending'),
  getOverdue: () => api.get('/api/cleaning-tasks/overdue'),
  start: (id) => api.post(`/api/cleaning-tasks/${id}/start`),
  complete: (id, data) => api.post(`/api/cleaning-tasks/${id}/complete`, data),
  cancel: (id) => api.post(`/api/cleaning-tasks/${id}/cancel`),
};

// Deposit Deduction API
export const depositDeductionApi = {
  getAll: () => api.get('/api/deposit-deductions'),
  getById: (id) => api.get(`/api/deposit-deductions/${id}`),
  getByBooking: (bookingId) => api.get(`/api/deposit-deductions/booking/${bookingId}`),
  getPending: () => api.get('/api/deposit-deductions/pending'),
  approve: (id, reviewer) => 
    api.post(`/api/deposit-deductions/${id}/approve?reviewer=${reviewer || 'system'}`),
  reject: (id, reviewer) => 
    api.post(`/api/deposit-deductions/${id}/reject?reviewer=${reviewer || 'system'}`),
};

// Settlement API
export const settlementApi = {
  getAll: () => api.get('/api/settlements'),
  getById: (id) => api.get(`/api/settlements/${id}`),
  getByLandlord: (landlordId) => api.get(`/api/settlements/landlord/${landlordId}`),
  getAvailable: () => api.get('/api/settlements/available'),
  getByStatus: (status) => api.get(`/api/settlements/status/${status}`),
  settle: (id) => api.post(`/api/settlements/${id}/settle`),
};

// Review API
export const reviewApi = {
  getAll: () => api.get('/api/reviews'),
  getById: (id) => api.get(`/api/reviews/${id}`),
  getByHouse: (houseId) => api.get(`/api/reviews/house/${houseId}`),
  getByBooking: (bookingId) => api.get(`/api/reviews/booking/${bookingId}`),
  getBad: () => api.get('/api/reviews/bad'),
  create: (data) => api.post('/api/reviews', data),
  reinstateHouse: (houseId, operator) => 
    api.post(`/api/reviews/house/${houseId}/reinstate?operator=${operator || 'system'}`),
};

// Monthly Settlement API
export const monthlySettlementApi = {
  getAll: () => api.get('/api/monthly-settlements'),
  getById: (id) => api.get(`/api/monthly-settlements/${id}`),
  getByLandlord: (landlordId) => api.get(`/api/monthly-settlements/landlord/${landlordId}`),
  getByMonth: (year, month) => 
    api.get(`/api/monthly-settlements/month?year=${year}&month=${month}`),
  generate: (landlordId, year, month) => 
    api.post(`/api/monthly-settlements/generate?landlordId=${landlordId}&year=${year}&month=${month}`),
  generateAll: (year, month) => 
    api.post(`/api/monthly-settlements/generate-all?year=${year}&month=${month}`),
  generatePreviousMonth: () => 
    api.post('/api/monthly-settlements/generate-previous-month'),
};

export default api;
