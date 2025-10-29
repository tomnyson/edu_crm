import { Autocomplete as MUIAutocomplete, Popper } from "@mui/material";
import CircularProgress from "@mui/material/CircularProgress";
import TextField from "@mui/material/TextField";
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { BASE_URL, httpClient } from "../../services/HttpClient";

const CustomPopper = (props) => {
  return (
    <Popper
      {...props}
      placement="bottom"
      style={{ width: props.anchorEl.clientWidth, zIndex: 15003, height: "5px" }}
    />
  );
};

const Autocomplete = ({ requestConfig, placeholder, ...props }) => {
  const { t } = useTranslation();

  const [open, setOpen] = useState(false);
  const [options, setOptions] = useState(null);
  const [queryValue, setQueryValue] = useState("");
  const loading = open && options && options.length === 0;

  const sort = (list, label) => {
    const sortedList = list.sort((obj1, obj2) => {
      const value = getLabelValue(obj1, label);
      const valueToCompare = getLabelValue(obj2, label);
      return value.localeCompare(valueToCompare);
    });
    return sortedList;
  };

  const getResponseOptions = (res, responseField, label) => {
    if (responseField) {
      if (Object.prototype.toString.call(responseField) === "[object Function]") {
        return sort(responseField(res), label);
      } else {
        return sort(res[responseField], label);
      }
    } else {
      const resOptions = Array.isArray(res) ? res : [res];
      return sort(resOptions, label);
    }
  };

  useEffect(() => {
    let active = true;
    if (!loading) {
      return undefined;
    }
    const { url, paramsObj, responseField, label } = requestConfig;
    httpClient
      .get(`${BASE_URL}${url}${queryValue}`, paramsObj || {})
      .then((res) => {
        if (active) {
          const responseOptions = getResponseOptions(res, responseField, label);
          if (responseOptions.length === 0) {
            setOptions(null);
          } else {
            setOptions(responseOptions);
          }
        }
      })
      .catch(console.debug);

    return () => {
      active = false;
    };
  }, [loading]);

  useEffect(() => {
    if (queryValue) {
      const timeOutId = setTimeout(() => {
        setOpen(true);
        setOptions([]);
      }, 200);
      return () => clearTimeout(timeOutId);
    }
  }, [queryValue]);

  useEffect(() => {
    if (!open) {
      setOptions([]);
    }
  }, [open]);

  const getLabelValue = (obj, fieldOrCallback) => {
    if (Object.prototype.toString.call(fieldOrCallback) === "[object Function]") {
      return fieldOrCallback(obj) || "";
    }
    return obj[fieldOrCallback] || "";
  };

  return (
    <MUIAutocomplete
      {...props}
      id="asynchronous"
      open={open}
      onOpen={() => {
        setOpen(true);
      }}
      onClose={() => {
        setOpen(false);
      }}
      isOptionEqualToValue={(option, value) => {
        if (!requestConfig.value) {
          return !value || option === value;
        }
        return (
          !value[requestConfig.value] || option[requestConfig.value] === value[requestConfig.value]
        );
      }}
      getOptionLabel={(option) => getLabelValue(option, requestConfig.label)}
      options={options || []}
      onInputChange={(e) => {
        if (Object.prototype.toString.call(requestConfig.onQueryChange) === "[object Function]") {
          setQueryValue(requestConfig.onQueryChange(e?.target?.value || ""));
        }
      }}
      loading={loading}
      size="small"
      fullWidth={true}
      PopperComponent={CustomPopper}
      renderInput={(params) => (
        <TextField
          {...params}
          label={t(placeholder)}
          InputProps={{
            ...params.InputProps,
            endAdornment: (
              <>
                {loading ? <CircularProgress color="inherit" size={20} /> : null}
                {params.InputProps.endAdornment}
              </>
            )
          }}
        />
      )}
    />
  );
};
export default Autocomplete;
