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
Attribute "default": {
	type: "String",
	entityType: "Product"
}
Attribute "visible": {
	type: "String",
	entityType: "Product"
}
Product "Kconfig-Root": {
	name: "Kconfig-Root",
	isAbstract: true,
	partialProduct: "true",
	requires: ["Engine"]
}
Product "Radio": {
	name: "Radio",
	isAbstract: false,
	partialProduct: "true",
	prompt: "Radio",
	implements: ["Kconfig-Root"]
}
Product "USB": {
	name: "USB",
	isAbstract: false,
	partialProduct: "true",
	default: "y",
	visible: "Bluetooth",
	prompt: "USB",
	implements: ["Radio"]
}
Product "Bluetooth": {
	name: "Bluetooth",
	isAbstract: false,
	partialProduct: "true",
	prompt: "Bluetooth",
	implements: ["Radio"]
}
Product "Engine": {
	name: "Engine",
	isAbstract: true,
	partialProduct: "true",
	prompt: "Engine",
	implements: ["Kconfig-Root"]
}
Product "Petrol": {
	name: "Petrol",
	isAbstract: false,
	partialProduct: "true",
	prompt: "Petrol",
	implements: ["Engine"],
	excludes: ["Electric"]
}
Product "Towbar": {
	name: "Towbar",
	isAbstract: false,
	partialProduct: "true",
	prompt: "Towbar",
	implements: ["Petrol"]
}
Product "Electric": {
	name: "Electric",
	isAbstract: false,
	partialProduct: "true",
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
