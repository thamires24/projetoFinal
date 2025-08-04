import axios from "axios";

export const ResquestAlunoAPI =async(nome, codMatricula, email, turma) => {
    const url=import.meta.env.VITE_URL_API;
    const baseurl=`${url}/alunos`;
    // const teste=url+"/auth/login"

    const headers={
        'Content-Type':'application/json'
    }

    const aluno={
        nome:nome,
        codMatricula:codMatricula,
        email:email,
        turma:turma,

    }

    try {
        const response=await axios.post(baseurl, aluno, {headers:headers})
        return response
    } catch (error) {
        console.log(error)
        return error
    }
}