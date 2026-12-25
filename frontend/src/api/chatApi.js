import axiosClient from './axiosClient';

export const chatApi = {
  async getHistory(matchId, limit = 80) {
    const { data } = await axiosClient.get(`/matches/${matchId}/chat`, { params: { limit } });
    return data;
  },
  async sendMessage(matchId, content) {
    const { data } = await axiosClient.post(`/matches/${matchId}/chat`, { content });
    return data;
  },
};
