(ns io.github.tomboyo.lily.compiler.operations-v2-test
  (:require [clojure.test :refer :all]
            [io.github.tomboyo.lily.compiler.test :refer [fixture generate resolve-name relative-class-name]])
  (:import [io.github.tomboyo.lily.http.model Operation]))

(use-fixtures :each fixture)

(def http-methods
  ["delete" "get" "head" "patch" "post" "put" "options" "trace"])

(deftest function-per-operation
  (testing (str "Operations defines factory functions to create Operation for "
                "each OAS operation")
    (generate
      {"paths" {"/foo{;bar}"    {"get"  {"operationId" "getFoo"}
                                 "post" {"operationId" "postFoo"}}
                "/bar/baz/bang" {"delete" {"operationId" "deleteBang"}}}})
    (doseq [op ["getFoo" "postFoo" "deleteBang"]
            :let [result (eval `(~(resolve-name (str "Operations/" op))))]]
      (is (instance? Operation result)))))

(deftest operation-methods
  (testing "each Operation has the correct HTTP method"
    (generate
      {"paths"
       {"/foo" (->> (for [method http-methods]
                      [method {"operationId" (str "op" method)}])
                    (into {}))}})
    (doseq [method http-methods
            :let [op (eval `(~(resolve-name (str "Operations/op" method))))]]
      (is (= method (.toLowerCase (.httpMethod op)))))))
