import React, {createContext, useMemo, useState, useContext} from 'react'
import { ThemeProvider as MuiThemeProvider, createTheme } from '@mui/material/styles'

const ThemeContext = createContext();

export function useCustomTheme() {
    return useContext(ThemeContext);
}

export function ThemeProvider({children}) {
    const [mode, setMode] = useState('light');

const toggleTheme = () =>{
    setMode((prev) => (prev === 'light' ? 'dark': 'light'));
}

const theme = useMemo(
    () =>
        createTheme({
            palette: {
                mode,
                primary: {
                    main: '#198E3C',
                    cordepao: '#FFF4E6'
                },
                secondary: {
                    main: '#BD2915'

                },
            },
        }),
        [mode]
    );

    return (
        <ThemeContext.Provider value={{mode, toggleTheme }}>
            <MuiThemeProvider theme={theme}>{children}</MuiThemeProvider>
        </ThemeContext.Provider>
    )

}
