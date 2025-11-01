import React, { useEffect, useState } from "react";
import axios from "axios";
import { API_ENDPOINT } from "./config";
import { Alert, CircularProgress } from "@mui/material";

interface Profile {
  id: number;
  firstName: string;
  lastName: string;
  userName: string;
  email: string;
  accountType: string;
}

const ProfilePage = () => {}
  


export default ProfilePage;
