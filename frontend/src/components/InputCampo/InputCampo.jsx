import React from 'react';
import styles from './InputCampo.module.css';

export default function InputCampo({ label, name, value, onChange, placeholder = "", type = "text", options = [], ...rest }) {
  return (
    <div className={styles.inputGroup}>
      <label htmlFor={name}>{label}</label>
      {type === "select" ? (
        <select
          id={name}
          name={name}
          value={value}
          onChange={onChange}
          className={styles.input}
          {...rest}
        >
          <option value="">Selecione...</option>
          {options.map((opt) => (
            <option key={opt.value} value={opt.value}>
              {opt.label}
            </option>
          ))}
        </select>
      ) : (
        <input
          id={name}
          name={name}
          value={value}
          onChange={onChange}
          className={styles.input}
          placeholder={placeholder}
          type={type}
          {...rest}
        />
      )}
    </div>
  );
}
