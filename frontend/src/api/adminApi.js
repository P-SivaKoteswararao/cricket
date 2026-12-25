import axiosClient from './axiosClient';

export const adminApi = {
  async getOverview() {
    const { data } = await axiosClient.get('/admin/overview');
    return data;
  },
  async startSimulation(matchId) {
    const { data } = await axiosClient.post(`/admin/matches/${matchId}/simulate/start`);
    return data;
  },
  async stopSimulation(matchId) {
    const { data } = await axiosClient.post(`/admin/matches/${matchId}/simulate/stop`);
    return data;
  },
  async stepBall(matchId) {
    const { data } = await axiosClient.post(`/admin/matches/${matchId}/simulate/step`);
    return data;
  },
  async resetCycle(matchId) {
    const { data } = await axiosClient.post(`/admin/matches/${matchId}/simulate/reset`);
    return data;
  },
  async getConnections() {
    const { data } = await axiosClient.get('/admin/connections');
    return data;
  },
};
