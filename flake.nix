{
  description = "Dev shell + packaged JUnit Console";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-24.05";

  outputs = { self, nixpkgs }:
  let
    system = "x86_64-linux";
    pkgs = import nixpkgs { inherit system; };
  in {
    devShells.${system}.default = pkgs.mkShell {
      buildInputs = [
				pkgs.maven
				pkgs.jdk
				pkgs.plantuml
				];
			shellHook = ''
			echo 'SHELL ENVIRONMENT FOR CS 210 ENTERED'
			export PS1="(nix-shell) $PS1"
			'';
    };
  };
}
