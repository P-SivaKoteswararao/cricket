import axiosClient from './axiosClient';

export const aiApi = {
  async ask(matchId, question) {
    const { data } = await axiosClient.post(`/matches/${matchId}/ai/ask`, { question });
    return data;
  },
};
