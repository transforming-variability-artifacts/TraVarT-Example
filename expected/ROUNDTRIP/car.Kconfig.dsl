Attribute "partialProduct": {
	description: "Specifies if the given product is a partial one",
	defaultValue: "false",
	type: "String",
	entityType: "Product"
}
Attribute "prompt": {
	type: "String",
	entityType: "Product"
}
Attribute "factoryId": {
	type: "String",
	entityType: "Product"
}
Attribute "sourceFile": {
	type: "String",
	entityType: "Product"
}
Attribute "default": {
	type: "String",
	entityType: "Product"
}
Attribute "visible": {
	type: "String",
	entityType: "Product"
}
Attribute "uvlConstraints": {
	description: "The constraints of the UVL model",
	defaultValue: "",
	type: "String",
	entityType: "Product"
}
Attribute "uvlFeature": {
	description: "The feature in the UVL model",
	defaultValue: "",
	type: "String",
	entityType: "Product"
}
Attribute "uvlGroup": {
	description: "The group in the UVL model: its number, the position of the feature, its type and the feature above it",
	defaultValue: "",
	type: "String",
	entityType: "Product"
}
Product "Kconfig-Root": {
	name: "Kconfig-Root",
	isAbstract: true,
	partialProduct: "true",
	factoryId: "de.kit.kastel.travart.kconfig.factory.impl.KconfigModelFactory",
	sourceFile: "models/car.Kconfig",
	uvlConstraints: "!(Bluetooth) => (USB <=> Radio)",
	uvlFeature: "&quot;Kconfig-Root&quot; {factoryId 'de.kit.kastel.travart.kconfig.factory.impl.KconfigModelFactory', name 'Kconfig', abstract true, sourceFile 'models/car.Kconfig'}",
	requires: ["Engine"]
}
Product "Radio": {
	name: "Radio",
	isAbstract: false,
	partialProduct: "true",
	prompt: "Radio",
	uvlGroup: "1.1 optional Kconfig-Root",
	uvlFeature: "Radio {prompt 'Radio'}",
	implements: ["Kconfig-Root"]
}
Product "USB": {
	name: "USB",
	isAbstract: false,
	partialProduct: "true",
	default: "y",
	visible: "Bluetooth",
	prompt: "USB",
	uvlGroup: "1.1 optional Radio",
	uvlFeature: "USB {default 'y', visible 'Bluetooth', prompt 'USB'}",
	implements: ["Radio"]
}
Product "Bluetooth": {
	name: "Bluetooth",
	isAbstract: false,
	partialProduct: "true",
	prompt: "Bluetooth",
	uvlGroup: "1.2 optional Radio",
	uvlFeature: "Bluetooth {prompt 'Bluetooth'}",
	implements: ["Radio"]
}
Product "Engine": {
	name: "Engine",
	isAbstract: true,
	partialProduct: "true",
	prompt: "Engine",
	uvlGroup: "2.1 mandatory Kconfig-Root",
	uvlFeature: "Engine {abstract true, prompt 'Engine'}",
	implements: ["Kconfig-Root"]
}
Product "Petrol": {
	name: "Petrol",
	isAbstract: false,
	partialProduct: "true",
	prompt: "Petrol",
	uvlGroup: "1.1 alternative Engine",
	uvlFeature: "Petrol {prompt 'Petrol'}",
	implements: ["Engine"],
	excludes: ["Electric"]
}
Product "Towbar": {
	name: "Towbar",
	isAbstract: false,
	partialProduct: "true",
	prompt: "Towbar",
	uvlGroup: "1.1 optional Petrol",
	uvlFeature: "Towbar {prompt 'Towbar'}",
	implements: ["Petrol"]
}
Product "Electric": {
	name: "Electric",
	isAbstract: false,
	partialProduct: "true",
	uvlGroup: "1.2 alternative Engine",
	uvlFeature: "Electric {prompt 'Electric'}",
	implements: ["Engine"],
	excludes: ["Petrol"]
}
Product "Kconfig-Root_product": {
	name: "Kconfig-Root_product",
	isAbstract: true,
	requires: ["Kconfig-Root","Engine"]
}
Constraint "C1": {
	definition: "Bluetooth, USB, Radio -> not Bluetooth implies (USB implies Radio) and (Radio implies USB)"
}
