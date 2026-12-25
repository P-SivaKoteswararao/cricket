import axiosClient from './axiosClient';

export const matchApi = {
  async list(status) {
    const params = status ? { status } : undefined;
    const { data } = await axiosClient.get('/matches', { params });
    return data;
  },
  async getDetail(matchId) {
    const { data } = await axiosClient.get(`/matches/${matchId}`);
    return data;
  },
  async getScorecard(matchId) {
    const { data } = await axiosClient.get(`/matches/${matchId}/scorecard`);
    return data;
  },
  async getOvers(matchId) {
    const { data } = await axiosClient.get(`/matches/${matchId}/overs`);
    return data;
  },
  async getBalls(matchId, since, limit = 100) {
    const params = { limit };
    if (since !== undefined && since !== null) params.since = since;
    const { data } = await axiosClient.get(`/matches/${matchId}/balls`, { params });
    return data;
  },
};
