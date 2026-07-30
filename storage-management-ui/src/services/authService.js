import axios from "axios";
import API_BASE_URL from "../config/api";

export const login = async (username, password) => {

    const response = await axios.post(
        `${API_BASE_URL}/auth/login`,
        {
            username,
            password
        }
    );

    return response.data;

};
export const logout = async () => {

    const token = localStorage.getItem("accessToken");

    const response = await axios.post(

        `${API_BASE_URL}/auth/logout`,

        {},

        {
            headers: {
                Authorization: `Bearer ${token}`
            }
        }

    );

    return response.data;

};