/* eslint-disable */
function fn() {
	var env = karate.env;
	if (!env) {
		env = 'integracion';
	}

	var config = {
		baseUrl: '',
		tokenUrl: '',
		tokenResource: '',
		tokenBearer: '',
		subscriptionKey: '',
		acceptHeader: 'application/json',
		contentTypeHeader: 'application/json',
	};

	if (env == 'integracion') {
		config.baseUrl = 'https://serverest.dev';
		config.tokenUrl = '';
        config.tokenResource = 'a9b7ab93-7466-45d2-ad8f-ac8366f33f09';
        config.tokenBearer = 'ZTM3Y2IwNWEtNWVkYS00ZDM4LWEyOWQtMTcwYWM4NTQyZTg1OklnQThRfjhBY35YN1VxSVIyflZ0M0xUMzhxNFFtQ2dGV3lTRTVhV0w='
        config.subscriptionKey = '8406977664c54178942cafd5668c682f';
	}

	if (env == 'certificacion') {
		config.tokenUrl = '';
		config.tokenResource = '';
		config.tokenBearer = ''
		config.subscriptionKey = '';
	}
	
	if (env == 'produccion') {
		config.tokenUrl = '';
		config.tokenResource = '';
		config.tokenBearer = ''
		config.subscriptionKey = '';
	}

	karate.configure('connectTimeout', 5000);
	karate.configure('readTimeout', 5000);
	karate.configure('logPrettyRequest', true);
	karate.configure('logPrettyResponse', true);
	return config;
}