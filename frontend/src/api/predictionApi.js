import axiosClient from './axiosClient';

export const predictionApi = {
  async getUpcoming(matchId) {
    const { data } = await axiosClient.get(`/matches/${matchId}/predictions/upcoming`);
    return data;
  },
  async submit(matchId, payload) {
    const { data } = await axiosClient.post(`/matches/${matchId}/predictions`, payload);
    return data;
  },
  async getMyHistory(matchId) {
    const params = matchId ? { matchId } : undefined;
    const { data } = await axiosClient.get('/predictions/me', { params });
    return data;
  },
};
