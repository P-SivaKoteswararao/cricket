import axiosClient from './axiosClient';

export const leaderboardApi = {
  async get(limit = 50) {
    const { data } = await axiosClient.get('/leaderboard', { params: { limit } });
    return data;
  },
};
