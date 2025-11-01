import axios from "axios";

export const showError = (error: any, setError: (msg: string) => void, default_msg: string) => {
  try {
    if (axios.isAxiosError(error)) {
      setError(error.response?.data || "An error occurred");
    }
  } catch (error) {
    setError(default_msg);
  }
};