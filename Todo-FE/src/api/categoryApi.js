import axiosClient from './axiosClient';

export const categoryApi = {
    getAll: () => {
        return axiosClient.get('/categories');
    },
    create: (data) => {
        return axiosClient.post('/categories', data);
    }
};
