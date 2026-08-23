import axios from "axios";

export const showError = (error: unknown, setError: (msg: string) => void, default_msg: string) => {
  try {
    if (axios.isAxiosError(error)) {
      setError(error.response?.data || "An error occurred");
    }
  } catch {
    setError(default_msg);
  }
};