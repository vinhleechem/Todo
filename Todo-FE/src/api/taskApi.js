import axiosClient from './axiosClient';

export const taskApi = {
    getAll: (params) => {
        return axiosClient.get('/tasks', { params });
    },
    getById: (id) => {
        return axiosClient.get(`/tasks/${id}`);
    },
    create: (data) => {
        return axiosClient.post('/tasks', data);
    },
    update: (id, data) => {
        return axiosClient.put(`/tasks/${id}`, data);
    },
    toggleStatus: (id) => {
        return axiosClient.patch(`/tasks/${id}/toggle`);
    },
    delete: (id) => {
        return axiosClient.delete(`/tasks/${id}`);
    }
};
