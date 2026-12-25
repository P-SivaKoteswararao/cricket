import axiosClient from './axiosClient';

export const authApi = {
  async login(payload) {
    const { data } = await axiosClient.post('/auth/login', payload);
    return data;
  },
  async signup(payload) {
    const { data } = await axiosClient.post('/auth/signup', payload);
    return data;
  },
  async me() {
    const { data } = await axiosClient.get('/auth/me');
    return data;
  },
};
