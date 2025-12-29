class NearByConnectionsPlugin{
	constructor(){
	}

	startAdvertising(strategy, serviceId, endpointName){
		return new Promise(function(resolve, reject){
			cordova.exec(
				function(result){
					resolve(result);
				},
				function(err){
					reject(err);
				},
				"NearByConnectionsPlugin", "startAdvertising",
				[strategy, serviceId, endpointName]);
		});
	}

	stopAdvertising(){
		return new Promise(function(resolve, reject){
			cordova.exec(
				function(result){
					resolve(result);
				},
				function(err){
					reject(err);
				},
				"NearByConnectionsPlugin", "stopAdvertising",
				[]);
		});
	}

	disconnectAdvertising(){
		return new Promise(function(resolve, reject){
			cordova.exec(
				function(result){
					resolve(result);
				},
				function(err){
					reject(err);
				},
				"NearByConnectionsPlugin", "disconnectAdvertising",
				[]);
		});
	}

	disconnectFromEndpoint(endpointId){
		return new Promise(function(resolve, reject){
			cordova.exec(
				function(result){
					resolve(result);
				},
				function(err){
					reject(err);
				},
				"NearByConnectionsPlugin", "disconnectFromEndpoint",
				[endpointId]);
		});
	}
	
	startDiscovery(strategy, serviceId, endpointName){
		return new Promise(function(resolve, reject){
			cordova.exec(
				function(result){
					resolve(result);
				},
				function(err){
					reject(err);
				},
				"NearByConnectionsPlugin", "startDiscovery",
				[strategy, serviceId, endpointName]);
		});
	}

	sendResponse(message, isBase64Encode){
		return new Promise(function(resolve, reject){
			cordova.exec(
				function(result){
					resolve(result);
				},
				function(err){
					reject(err);
				},
				"NearByConnectionsPlugin", "sendResponse",
				[message, isBase64Encode]);
		});
	}
	
	sendRequestAll(message, isBase64Encode){
		return new Promise(function(resolve, reject){
			cordova.exec(
				function(result){
					resolve(result);
				},
				function(err){
					reject(err);
				},
				"NearByConnectionsPlugin", "sendRequestAll",
				[message, isBase64Encode]);
		});
	}

	sendRequest(endpointId, message, isBase64Encode){
		return new Promise(function(resolve, reject){
			cordova.exec(
				function(result){
					resolve(result);
				},
				function(err){
					reject(err);
				},
				"NearByConnectionsPlugin", "sendRequest",
				[endpointId, message, isBase64Encode]);
		});
	}

	disconnectDiscovery(){
		return new Promise(function(resolve, reject){
			cordova.exec(
				function(result){
					resolve(result);
				},
				function(err){
					reject(err);
				},
				"NearByConnectionsPlugin", "disconnectDiscovery",
				[]);
		});
	}

	stopDiscovery(){
		return new Promise(function(resolve, reject){
			cordova.exec(
				function(result){
					resolve(result);
				},
				function(err){
					reject(err);
				},
				"NearByConnectionsPlugin", "stopDiscovery",
				[]);
		});
	}

	setCallback(enable, callback){
		cordova.exec(
			function(result){
				callback(result);
			},
			function(err){
				console.error("setCallback call failed");
			},
			"NearByConnectionsPlugin", "setCallback",
			[enable]);
	}
}

module.exports = new NearByConnectionsPlugin();
