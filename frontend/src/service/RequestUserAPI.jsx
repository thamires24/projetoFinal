import axios from "axios";

export const ResquestUserAPI =async(email, senha) => {
    const url=import.meta.env.VITE_URL_API;
    const baseurl=`${url}/auth/login`;
    // const teste=url+"/auth/login"

    const headers={
        'Content-Type':'application/json'
    }

    const user={
        email:email,
        senha:senha
    }

    try {
        const response=await axios.post(baseurl, user, {headers:headers})
        return response
    } catch (error) {
        console.log(error)
        return error
    }
}